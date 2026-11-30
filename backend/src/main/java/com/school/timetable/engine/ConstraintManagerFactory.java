package com.school.timetable.engine;

import com.school.timetable.engine.constraint.*;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.entity.ClassTeacherAssignment;
import com.school.timetable.entity.Period;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.SubjectTeachingLoad;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.engine.builder.SlotBuilder;
import com.school.timetable.engine.placement.SubjectDayPlanner;
import com.school.timetable.engine.validation.ClassTeacherSupport;
import com.school.timetable.repository.TeacherPreferenceRepository;
import com.school.timetable.repository.TeacherSubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ConstraintManagerFactory {

    private final TeacherSubjectRepository teacherSubjectRepository;
    private final TeacherPreferenceRepository teacherPreferenceRepository;
    private final SubjectDayPlanner subjectDayPlanner;

    public ConstraintManager create(boolean excludeRoomConstraints,
                                    List<TeachingAssignment> assignments,
                                    List<TeachingAssignment> allAssignmentsForLoad,
                                    List<Period> periodTemplate,
                                    List<Teacher> teachers,
                                    List<SubjectTeachingLoad> teachingLoads,
                                    List<ClassTeacherAssignment> classTeachers,
                                    List<Activity> activities,
                                    int workingDays,
                                    int maxPeriodsPerDay) {

        ConstraintManager manager = new ConstraintManager();
        int firstTeachingPeriodIndex = SlotBuilder.firstTeachingPeriodIndex(periodTemplate);
        Map<String, Long> classTeacherBySection =
                ClassTeacherSupport.effectiveClassTeachers(classTeachers, assignments);

        // Teacher/class occupancy is enforced by SchedulerEngine.ScheduleState before
        // constraint checks; re-scanning the entry list here is redundant and expensive.

        if (!excludeRoomConstraints) {
            manager.addConstraint(new RoomConflictConstraint());
            manager.addConstraint(new RoomTypeConstraint());
        }

        manager.addConstraint(new TeacherAvailabilityConstraint());
        // Contiguity is naturally limited by lunch/tea breaks in the period grid.
        // Do not add a second hard consecutive-period cap — it causes false infeasibility
        // when shared teachers must pack tightly across classes.
        manager.addConstraint(new TeacherWorkloadConstraint(maxPeriodsPerDay, maxPeriodsPerDay));
        manager.addConstraint(new TeacherSubjectConstraint(teacherSubjectRepository, assignments));
        manager.addConstraint(new ClassTeacherFirstPeriodConstraint(
                classTeacherBySection,
                firstTeachingPeriodIndex));
        List<TeachingAssignment> loadSource =
                allAssignmentsForLoad != null ? allAssignmentsForLoad : assignments;
        manager.addConstraint(new TeacherTeachingLoadConstraint(teachers, loadSource));
        manager.addConstraint(new SubjectWeeklyHoursConstraint(teachingLoads));
        manager.addConstraint(new SubjectOncePerDayConstraint(activities, workingDays));
        manager.addConstraint(new TeacherSectionDayLoadConstraint(activities));
        manager.addConstraint(new BreakSlotConstraint());

        return manager;
    }

    public ConstraintManager create(boolean excludeRoomConstraints,
                                    List<TeachingAssignment> assignments,
                                    List<Period> periodTemplate,
                                    List<Teacher> teachers,
                                    List<SubjectTeachingLoad> teachingLoads,
                                    List<ClassTeacherAssignment> classTeachers,
                                    List<Activity> activities,
                                    int workingDays,
                                    int maxPeriodsPerDay) {
        return create(
                excludeRoomConstraints,
                assignments,
                assignments,
                periodTemplate,
                teachers,
                teachingLoads,
                classTeachers,
                activities,
                workingDays,
                maxPeriodsPerDay);
    }

    public SoftConstraintManager createSoftConstraintManager(List<Subject> subjects) {
        SoftConstraintManager soft = new SoftConstraintManager();
        soft.addConstraint(new SubjectSpreadConstraint(50));
        soft.addConstraint(new SubjectPriorityConstraint(subjects));
        soft.addConstraint(new TeacherPreferenceConstraint(teacherPreferenceRepository));
        return soft;
    }

    public SchedulerEngine createEngine(boolean excludeRoomConstraints,
                                        List<TeachingAssignment> assignments,
                                        List<TeachingAssignment> allAssignmentsForLoad,
                                        List<Period> periodTemplate,
                                        List<Subject> subjects,
                                        List<Teacher> teachers,
                                        List<SubjectTeachingLoad> teachingLoads,
                                        List<ClassTeacherAssignment> classTeachers,
                                        List<Activity> activities,
                                        int workingDays,
                                        int maxPeriodsPerDay) {
        Map<Long, Integer> subjectPriorities = buildSubjectPriorities(subjects);
        return new SchedulerEngine(
                create(
                        excludeRoomConstraints,
                        assignments,
                        allAssignmentsForLoad,
                        periodTemplate,
                        teachers,
                        teachingLoads,
                        classTeachers,
                        activities,
                        workingDays,
                        maxPeriodsPerDay),
                createSoftConstraintManager(subjects),
                subjectDayPlanner,
                subjectPriorities);
    }

    public SchedulerEngine createEngine(boolean excludeRoomConstraints,
                                        List<TeachingAssignment> assignments,
                                        List<Period> periodTemplate,
                                        List<Subject> subjects,
                                        List<Teacher> teachers,
                                        List<SubjectTeachingLoad> teachingLoads,
                                        List<ClassTeacherAssignment> classTeachers,
                                        List<Activity> activities,
                                        int workingDays,
                                        int maxPeriodsPerDay) {
        return createEngine(
                excludeRoomConstraints,
                assignments,
                assignments,
                periodTemplate,
                subjects,
                teachers,
                teachingLoads,
                classTeachers,
                activities,
                workingDays,
                maxPeriodsPerDay);
    }

    private Map<Long, Integer> buildSubjectPriorities(List<Subject> subjects) {
        if (subjects == null || subjects.isEmpty()) {
            return Map.of();
        }
        return subjects.stream()
                .filter(subject -> subject.getId() != null)
                .collect(Collectors.toMap(
                        Subject::getId,
                        SubjectPriorityConstraint::computePriority,
                        (left, right) -> left,
                        HashMap::new));
    }
}
