package com.school.timetable.service.impl;

import com.school.timetable.engine.ConstraintManagerFactory;
import com.school.timetable.engine.SchedulerEngine;
import com.school.timetable.engine.builder.ActivityBuilder;
import com.school.timetable.engine.builder.SlotBuilder;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.engine.model.TimetableInput;
import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.repository.TeachingAssignmentRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.repository.TimetableRepository;
import com.school.timetable.service.TimetableRegenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.school.timetable.entity.Day;
import com.school.timetable.entity.Period;
import com.school.timetable.entity.SchoolScheduleConfig;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.SubjectTeachingLoad;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.WorkingDayConfig;
import com.school.timetable.repository.ClassTeacherAssignmentRepository;
import com.school.timetable.repository.DayRepository;
import com.school.timetable.repository.PeriodRepository;
import com.school.timetable.repository.RoomRepository;
import com.school.timetable.repository.SchoolScheduleConfigRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.SubjectTeachingLoadRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.repository.WorkingDayConfigRepository;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableRegenerationServiceImpl implements TimetableRegenerationService {

    private static final int DEFAULT_PERIODS_PER_DAY = 6;
    private static final int DEFAULT_DAYS_PER_WEEK = 5;

    private final TimetableEntryRepository timetableEntryRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final TimetableRepository timetableRepository;
    private final RoomRepository roomRepository;
    private final SchoolScheduleConfigRepository configRepository;
    private final WorkingDayConfigRepository workingDayConfigRepository;
    private final DayRepository dayRepository;
    private final PeriodRepository periodRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectTeachingLoadRepository subjectTeachingLoadRepository;
    private final ClassTeacherAssignmentRepository classTeacherAssignmentRepository;

    private final ActivityBuilder activityBuilder;
    private final SlotBuilder slotBuilder;
    private final ConstraintManagerFactory constraintManagerFactory;

    @Override
    public void regenerateUnlocked(Long timetableId) {

        var timetable = timetableRepository.findById(timetableId)
                .orElseThrow();

        Long schoolId = timetable.getSchoolId();

        List<TeachingAssignment> assignments =
                teachingAssignmentRepository.findBySchoolId(schoolId);

        List<Activity> activities =
                activityBuilder.buildActivities(assignments);

        List<com.school.timetable.entity.TimetableEntry> lockedEntries =
                timetableEntryRepository.findByTimetableIdAndLockedTrue(timetableId);

        List<TimetableEntry> lockedEngineEntries = lockedEntries.stream()
                .map(e -> new TimetableEntry(
                        new Activity(
                                e.getClassId(),
                                e.getSectionId(),
                                e.getSubjectId(),
                                e.getTeacherId(),
                                e.getRoomId(),
                                1
                        ),
                        new Slot(
                                e.getDayOfWeek(),
                                e.getPeriodIndex(),
                                e.getRoomId(),
                                null
                        )
                ))
                .collect(Collectors.toList());

        List<Slot> slots;

        List<Day> schoolDays = dayRepository.findBySchoolIdOrderByOrderIndex(schoolId);
        List<Period> schoolPeriods = periodRepository.findBySchoolIdOrderByOrderIndex(schoolId);
        List<WorkingDayConfig> workingDays =
                workingDayConfigRepository.findBySchoolIdOrderByDayOfWeekAsc(schoolId);
        Optional<SchoolScheduleConfig> scheduleConfig = configRepository.findBySchoolId(schoolId);

        int defaultPeriodsPerDay =
                resolveDefaultPeriodsPerDay(schoolDays, workingDays, scheduleConfig);
        int defaultDaysPerWeek =
                resolveDefaultDaysPerWeek(schoolDays, workingDays, scheduleConfig);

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

        long workingDayCount = schoolDays.stream()
                .filter(d -> !Boolean.FALSE.equals(d.getWorkingDay()))
                .count();

        int days = workingDayCount > 0
                ? (int) workingDayCount
                : (!workingDays.isEmpty()
                ? workingDays.size()
                : scheduleConfig.map(SchoolScheduleConfig::getDaysPerWeek).orElse(defaultDaysPerWeek));

        int periodsPerDay =
                slots.stream()
                        .mapToInt(Slot::getPeriod)
                        .max()
                        .orElse(defaultPeriodsPerDay - 1) + 1;

        int maxTeachingPeriodsPerDay = slots.stream()
                .filter(slot -> !slot.isBreak())
                .collect(Collectors.groupingBy(Slot::getDay, Collectors.counting()))
                .values()
                .stream()
                .mapToInt(Long::intValue)
                .max()
                .orElse(defaultPeriodsPerDay);

        int teacherCount =
                (int) assignments.stream()
                        .map(TeachingAssignment::getTeacherId)
                        .distinct()
                        .count();

        int classCount =
                (int) assignments.stream()
                        .map(TeachingAssignment::getClassId)
                        .distinct()
                        .count();

        int roomCount =
                roomRepository.findBySchoolId(schoolId).size();
        
        activities.removeIf(activity ->

        lockedEntries.stream().anyMatch(entry ->

                entry.getTeacherId().equals(activity.getTeacherId())
                && entry.getSubjectId().equals(activity.getSubjectId())
                && entry.getClassId().equals(activity.getClassId())
                && entry.getSectionId().equals(activity.getSectionId())

        )
);

        TimetableInput input = new TimetableInput(
                activities,
                slots,
                teacherCount,
                classCount,
                roomCount,
                days,
                periodsPerDay
        );

        List<Subject> subjects = subjectRepository.findBySchoolId(schoolId);
        List<Teacher> teachers = teacherRepository.findBySchoolId(schoolId);
        List<SubjectTeachingLoad> teachingLoads =
                subjectTeachingLoadRepository.findBySchoolId(schoolId);
        var classTeachers = classTeacherAssignmentRepository.findBySchoolId(schoolId);

        SchedulerEngine schedulerEngine = constraintManagerFactory.createEngine(
                false,
                assignments,
                schoolPeriods,
                subjects,
                teachers,
                teachingLoads,
                classTeachers,
                activities,
                days,
                maxTeachingPeriodsPerDay);

        List<TimetableEntry> generated =
                schedulerEngine.generate(input, lockedEngineEntries);
        
        List<com.school.timetable.entity.TimetableEntry> entities =
                generated.stream().map(entry -> {

                    var entity = new com.school.timetable.entity.TimetableEntry();

                    entity.setTimetableId(timetableId);
                    entity.setSchoolId(schoolId);
                    entity.setClassId(entry.getActivity().getClassId());
                    entity.setSectionId(entry.getActivity().getSectionId());
                    entity.setTeacherId(entry.getActivity().getTeacherId());
                    entity.setSubjectId(entry.getActivity().getSubjectId());

                    entity.setDayOfWeek(entry.getSlot().getDay());
                    entity.setPeriodIndex(entry.getSlot().getPeriod());

                    entity.setLocked(false);

                    return entity;

                }).toList();

        timetableEntryRepository.saveAll(entities);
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
}