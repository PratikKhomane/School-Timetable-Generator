package com.school.timetable.service.impl;

import com.school.timetable.dto.TimetableGenerationRequest;
import com.school.timetable.engine.ConstraintManagerFactory;
import com.school.timetable.engine.SchedulerEngine;
import com.school.timetable.engine.builder.ActivityBuilder;
import com.school.timetable.engine.builder.SlotBuilder;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.engine.model.TimetableInput;
import com.school.timetable.engine.util.InputStatisticsBuilder;
import com.school.timetable.engine.placement.ClassTeacherFirstPeriodPlacer;
import com.school.timetable.engine.validation.ClassTeacherSupport;
import com.school.timetable.engine.validation.GenerationFeasibilityValidator;
import com.school.timetable.entity.ClassTeacherAssignment;
import com.school.timetable.entity.Day;
import com.school.timetable.entity.Period;
import com.school.timetable.entity.Room;
import com.school.timetable.entity.SchoolScheduleConfig;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.SubjectTeachingLoad;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.entity.Timetable;
import com.school.timetable.entity.WorkingDayConfig;
import com.school.timetable.repository.ClassTeacherAssignmentRepository;
import com.school.timetable.repository.ClassSubjectOfferingRepository;
import com.school.timetable.repository.DayRepository;
import com.school.timetable.repository.PeriodRepository;
import com.school.timetable.repository.RoomRepository;
import com.school.timetable.repository.SchoolScheduleConfigRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.SubjectTeachingLoadRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.repository.TeachingAssignmentRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.repository.TimetableRepository;
import com.school.timetable.repository.WorkingDayConfigRepository;
import com.school.timetable.service.TimetableGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableGenerationServiceImpl implements TimetableGenerationService {

    private static final int DEFAULT_PERIODS_PER_DAY = 6;
    private static final int DEFAULT_DAYS_PER_WEEK = 5;

    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final TimetableRepository timetableRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final SchoolScheduleConfigRepository configRepository;
    private final WorkingDayConfigRepository workingDayConfigRepository;
    private final DayRepository dayRepository;
    private final PeriodRepository periodRepository;
    private final ClassSubjectOfferingRepository classSubjectOfferingRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectTeachingLoadRepository subjectTeachingLoadRepository;
    private final ClassTeacherAssignmentRepository classTeacherAssignmentRepository;

    private final ActivityBuilder activityBuilder;
    private final SlotBuilder slotBuilder;
    private final ConstraintManagerFactory constraintManagerFactory;
    private final ClassTeacherFirstPeriodPlacer classTeacherFirstPeriodPlacer;
    private final RoomRepository roomRepository;
    private final PlatformTransactionManager transactionManager;

    @Override
    public List<TimetableEntry> generateForSchool(Long schoolId, TimetableGenerationRequest request) {

        final TimetableGenerationRequest effectiveRequest =
                request != null ? request : new TimetableGenerationRequest();

        if (effectiveRequest.getSectionId() != null && effectiveRequest.getClassId() == null) {
            throw new RuntimeException("sectionId requires classId to be set.");
        }

        // Full school and partial scopes: one engine run for the requested scope.
        // Full school schedules every class/section together (no class-by-class locking).
        return new TransactionTemplate(transactionManager)
                .execute(status -> generateForScope(schoolId, effectiveRequest));
    }

    private List<TimetableEntry> generateForScope(
            Long schoolId,
            TimetableGenerationRequest effectiveRequest) {
        return generateForScope(schoolId, effectiveRequest, null);
    }

    private List<TimetableEntry> generateForScope(
            Long schoolId,
            TimetableGenerationRequest effectiveRequest,
            Long sharedTimetableId) {

        List<TeachingAssignment> allAssignments =
                teachingAssignmentRepository.findBySchoolId(schoolId);
        List<TeachingAssignment> assignments =
                filterAssignments(
                        allAssignments,
                        schoolId,
                        effectiveRequest.getClassId(),
                        effectiveRequest.getSectionId());

        if (assignments.isEmpty()) {
            throw new RuntimeException("No valid teaching assignments found for school " + schoolId);
        }

        List<Room> rooms = effectiveRequest.isExcludeRoomConstraints()
                ? List.of()
                : roomRepository.findBySchoolId(schoolId);

        List<Activity> activities = activityBuilder.buildActivities(assignments);

        List<Day> schoolDays = dayRepository.findBySchoolIdOrderByOrderIndex(schoolId);
        List<Period> schoolPeriods = periodRepository.findBySchoolIdOrderByOrderIndex(schoolId);
        List<WorkingDayConfig> workingDays =
                workingDayConfigRepository.findBySchoolIdOrderByDayOfWeekAsc(schoolId);
        Optional<SchoolScheduleConfig> scheduleConfig =
                configRepository.findBySchoolId(schoolId);

        int defaultPeriodsPerDay =
                resolveDefaultPeriodsPerDay(schoolDays, workingDays, scheduleConfig);
        int defaultDaysPerWeek =
                resolveDefaultDaysPerWeek(schoolDays, workingDays, scheduleConfig);

        List<Slot> slots;
        if (!schoolDays.isEmpty()) {
            slots = slotBuilder.buildSlotsFromDays(schoolDays, defaultPeriodsPerDay, schoolPeriods);
        } else if (!workingDays.isEmpty()) {
            Set<Integer> breakIndices = SlotBuilder.breakIndicesFromPeriods(schoolPeriods);
            slots = slotBuilder.buildSlotsFromWorkingDays(workingDays, breakIndices);
        } else if (scheduleConfig.isPresent()) {
            SchoolScheduleConfig config = scheduleConfig.get();
            Set<Integer> breakIndices = SlotBuilder.breakIndicesFromPeriods(schoolPeriods);
            slots = slotBuilder.buildSlots(
                    config.getDaysPerWeek(),
                    config.getPeriodsPerDay(),
                    breakIndices);
        } else {
            throw new RuntimeException(
                    "No timetable slots could be built. Configure working days first.");
        }

        if (slots.isEmpty()) {
            throw new RuntimeException("No timetable slots could be built. Configure working days first.");
        }

        int teacherCount = InputStatisticsBuilder.calculateTeacherCount(assignments);
        int classCount = InputStatisticsBuilder.calculateClassCount(assignments);
        int roomCount = effectiveRequest.isExcludeRoomConstraints()
                ? 0
                : InputStatisticsBuilder.calculateRoomCount(rooms);

        long workingDayCount = schoolDays.stream()
                .filter(d -> !Boolean.FALSE.equals(d.getWorkingDay()))
                .count();

        int days = workingDayCount > 0
                ? (int) workingDayCount
                : (!workingDays.isEmpty()
                ? workingDays.size()
                : scheduleConfig.map(SchoolScheduleConfig::getDaysPerWeek).orElse(defaultDaysPerWeek));

        int periodsPerDay = slots.stream()
                .mapToInt(Slot::getPeriod)
                .max()
                .orElse(defaultPeriodsPerDay - 1) + 1;

        int maxTeachingPeriodsPerDay = computeMaxTeachingPeriodsPerDay(slots);

        List<ClassTeacherAssignment> classTeachers =
                classTeacherAssignmentRepository.findBySchoolId(schoolId);
        List<Teacher> teachers = teacherRepository.findBySchoolId(schoolId);
        List<SubjectTeachingLoad> teachingLoads =
                subjectTeachingLoadRepository.findBySchoolId(schoolId);
        List<Subject> subjects = subjectRepository.findBySchoolId(schoolId);

        GenerationFeasibilityValidator.validate(
                activities,
                slots,
                assignments,
                classTeachers,
                teachers,
                days,
                maxTeachingPeriodsPerDay);

        int firstTeachingPeriodIndex = SlotBuilder.firstTeachingPeriodIndex(schoolPeriods);
        Map<String, Long> classTeacherBySection =
                ClassTeacherSupport.effectiveClassTeachers(classTeachers, assignments);

        List<TimetableEntry> lockedFromExisting = timetableEntryRepository.findBySchoolId(schoolId)
                .stream()
                .filter(entry -> !isInGenerationScope(entry, effectiveRequest))
                .map(this::toEngineEntry)
                .toList();

        GenerationFeasibilityValidator.validateWithLockedEntries(
                activities,
                slots,
                lockedFromExisting);

        ClassTeacherFirstPeriodPlacer.PlacementResult placement =
                classTeacherFirstPeriodPlacer.reserve(
                        activities,
                        slots,
                        classTeacherBySection,
                        firstTeachingPeriodIndex,
                        lockedFromExisting);

        List<Activity> remainingActivities = placement.remaining();

        TimetableInput input = new TimetableInput(
                remainingActivities,
                slots,
                teacherCount,
                classCount,
                roomCount,
                days,
                periodsPerDay
        );

        SchedulerEngine engine = constraintManagerFactory.createEngine(
                effectiveRequest.isExcludeRoomConstraints(),
                assignments,
                allAssignments,
                schoolPeriods,
                subjects,
                teachers,
                teachingLoads,
                classTeachers,
                activities,
                days,
                maxTeachingPeriodsPerDay);

        List<TimetableEntry> lockedForEngine = new ArrayList<>(lockedFromExisting);
        lockedForEngine.addAll(placement.reserved());

        List<TimetableEntry> generatedEntries = new ArrayList<>(placement.reserved());
        generatedEntries.addAll(engine.generate(input, lockedForEngine));

        deleteEntriesInScope(schoolId, effectiveRequest);

        Timetable timetable;
        if (sharedTimetableId != null) {
            timetable = timetableRepository.findById(sharedTimetableId)
                    .orElseThrow(() -> new RuntimeException(
                            "Timetable record " + sharedTimetableId + " not found."));
        } else {
            timetable = new Timetable();
            timetable.setSchoolId(schoolId);
            timetable.setClassId(effectiveRequest.getClassId());
            timetable.setSectionId(effectiveRequest.getSectionId());
            timetable.setGenerated(true);
            timetable.setGeneratedAt(LocalDateTime.now());
            timetableRepository.save(timetable);
        }

        List<com.school.timetable.entity.TimetableEntry> entities =
                generatedEntries.stream().map(entry -> {
                    com.school.timetable.entity.TimetableEntry entity =
                            new com.school.timetable.entity.TimetableEntry();
                    entity.setTimetableId(timetable.getId());
                    entity.setSchoolId(schoolId);
                    entity.setClassId(entry.getClassId());
                    entity.setSectionId(entry.getActivity().getSectionId());
                    entity.setTeacherId(entry.getTeacherId());
                    entity.setSubjectId(entry.getSubjectId());
                    entity.setDayOfWeek(entry.getDay());
                    entity.setPeriodIndex(entry.getPeriod());
                    return entity;
                }).toList();

        timetableEntryRepository.saveAll(entities);

        return generatedEntries;
    }

    private int resolveDefaultPeriodsPerDay(
            List<Day> schoolDays,
            List<WorkingDayConfig> workingDays,
            Optional<SchoolScheduleConfig> scheduleConfig) {

        int fromDays = schoolDays.stream()
                .filter(d -> !Boolean.FALSE.equals(d.getWorkingDay()))
                .map(Day::getPeriodsPerDay)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
        if (fromDays > 0) {
            return fromDays;
        }

        int fromWorkingDays = maxPeriodsFromWorkingDays(workingDays);
        if (fromWorkingDays > 0) {
            return fromWorkingDays;
        }

        return scheduleConfig
                .map(SchoolScheduleConfig::getPeriodsPerDay)
                .orElse(DEFAULT_PERIODS_PER_DAY);
    }

    private int resolveDefaultDaysPerWeek(
            List<Day> schoolDays,
            List<WorkingDayConfig> workingDays,
            Optional<SchoolScheduleConfig> scheduleConfig) {

        long workingDayCount = schoolDays.stream()
                .filter(d -> !Boolean.FALSE.equals(d.getWorkingDay()))
                .count();
        if (workingDayCount > 0) {
            return (int) workingDayCount;
        }

        if (!workingDays.isEmpty()) {
            return workingDays.size();
        }

        return scheduleConfig
                .map(SchoolScheduleConfig::getDaysPerWeek)
                .orElse(DEFAULT_DAYS_PER_WEEK);
    }

    private int maxPeriodsFromWorkingDays(List<WorkingDayConfig> workingDays) {
        int defaultDuration = 30;
        int maxPeriods = 0;

        for (WorkingDayConfig dayConfig : workingDays) {
            LocalTime startTime = dayConfig.getStartTime();
            LocalTime endTime = dayConfig.getEndTime();
            if (startTime == null || endTime == null) {
                continue;
            }

            int durationMinutes = dayConfig.getPeriodDurationMinutes() != null
                    ? dayConfig.getPeriodDurationMinutes()
                    : defaultDuration;
            int totalMinutes = (int) Duration.between(startTime, endTime).toMinutes();
            maxPeriods = Math.max(maxPeriods, totalMinutes / durationMinutes);
        }

        return maxPeriods;
    }

    private int computeMaxTeachingPeriodsPerDay(List<Slot> slots) {
        return slots.stream()
                .filter(slot -> !slot.isBreak())
                .collect(Collectors.groupingBy(Slot::getDay, Collectors.counting()))
                .values()
                .stream()
                .mapToInt(Long::intValue)
                .max()
                .orElse(DEFAULT_PERIODS_PER_DAY);
    }

    private List<TeachingAssignment> filterAssignments(
            List<TeachingAssignment> assignments,
            Long schoolId,
            Long classIdFilter,
            Long sectionIdFilter) {

        Map<Long, Set<Long>> offeringsByClass = classSubjectOfferingRepository
                .findBySchoolId(schoolId)
                .stream()
                .collect(Collectors.groupingBy(
                        o -> o.getClassId(),
                        Collectors.mapping(o -> o.getSubjectId(), Collectors.toSet())
                ));

        return assignments.stream()
                .filter(ta -> classIdFilter == null || classIdFilter.equals(ta.getClassId()))
                .filter(ta -> sectionIdFilter == null || sectionIdFilter.equals(ta.getSectionId()))
                .filter(ta -> {
                    Set<Long> allowed = offeringsByClass.get(ta.getClassId());
                    if (allowed == null || allowed.isEmpty()) {
                        return true;
                    }
                    return allowed.contains(ta.getSubjectId());
                })
                .toList();
    }

    private boolean isInGenerationScope(
            com.school.timetable.entity.TimetableEntry entry,
            TimetableGenerationRequest request) {

        if (request.getClassId() == null) {
            return true;
        }
        if (!request.getClassId().equals(entry.getClassId())) {
            return false;
        }
        if (request.getSectionId() == null) {
            return true;
        }
        return request.getSectionId().equals(entry.getSectionId());
    }

    private void deleteEntriesInScope(Long schoolId, TimetableGenerationRequest request) {
        if (request.getClassId() == null) {
            timetableEntryRepository.deleteBySchoolId(schoolId);
        } else if (request.getSectionId() == null) {
            timetableEntryRepository.deleteBySchoolIdAndClassId(schoolId, request.getClassId());
        } else {
            timetableEntryRepository.deleteBySchoolIdAndClassIdAndSectionId(
                    schoolId,
                    request.getClassId(),
                    request.getSectionId());
        }
    }

    private TimetableEntry toEngineEntry(com.school.timetable.entity.TimetableEntry entity) {
        Activity activity = new Activity(
                entity.getClassId(),
                entity.getSectionId(),
                entity.getSubjectId(),
                entity.getTeacherId(),
                entity.getRoomId(),
                1);
        Slot slot = new Slot(
                entity.getDayOfWeek() != null ? entity.getDayOfWeek() : 0,
                entity.getPeriodIndex() != null ? entity.getPeriodIndex() : 0,
                entity.getRoomId(),
                null);
        return new TimetableEntry(activity, slot);
    }
}
