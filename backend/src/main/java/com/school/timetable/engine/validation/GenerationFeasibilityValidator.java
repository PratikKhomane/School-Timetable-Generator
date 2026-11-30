package com.school.timetable.engine.validation;

import com.school.timetable.engine.constraint.ClassTeacherFirstPeriodConstraint;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.ClassTeacherAssignment;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TeachingAssignment;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class GenerationFeasibilityValidator {

    private GenerationFeasibilityValidator() {
    }

    public static void validate(
            List<Activity> activities,
            List<Slot> slots,
            List<TeachingAssignment> assignments,
            List<ClassTeacherAssignment> classTeachers,
            List<Teacher> teachers,
            int workingDays,
            int maxPeriodsPerDay) {

        long availableSlots = slots.stream().filter(slot -> !slot.isBreak()).count();
        if (availableSlots == 0) {
            throw new RuntimeException("No teaching slots available. Configure working days and periods first.");
        }

        Map<String, Long> activitiesBySection = activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> ClassTeacherFirstPeriodConstraint.sectionKey(
                                activity.getClassId(),
                                activity.getSectionId()),
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : activitiesBySection.entrySet()) {
            if (entry.getValue() > availableSlots) {
                throw new RuntimeException(
                        "Section " + entry.getKey() + " requires " + entry.getValue()
                                + " periods per week but only " + availableSlots
                                + " teaching slots exist. Increase periods per day or reduce assignment hours.");
            }
        }

        Map<String, Long> subjectPeriodsBySection = activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> ClassTeacherFirstPeriodConstraint.sectionKey(
                                activity.getClassId(),
                                activity.getSectionId())
                                + ":" + activity.getSubjectId(),
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : subjectPeriodsBySection.entrySet()) {
            long weeklyPeriods = entry.getValue();
            int maxAllowed = workingDays * 2;
            if (weeklyPeriods > maxAllowed) {
                throw new RuntimeException(
                        "Subject in " + entry.getKey() + " has " + weeklyPeriods
                                + " periods per week. With " + workingDays + " working days, "
                                + "at most 2 periods of the same subject can be placed on one day "
                                + "(maximum " + maxAllowed + " per week). Reduce weekly periods.");
            }
        }

        Map<Long, Long> teacherWeeklyLoad = activities.stream()
                .collect(Collectors.groupingBy(Activity::getTeacherId, Collectors.counting()));

        for (Map.Entry<Long, Long> entry : teacherWeeklyLoad.entrySet()) {
            if (entry.getValue() > availableSlots) {
                throw new RuntimeException(
                        "Teacher ID " + entry.getKey() + " is assigned " + entry.getValue()
                                + " periods but only " + availableSlots + " teaching slots exist in the week.");
            }

            long minDaysNeeded = (entry.getValue() + maxPeriodsPerDay - 1) / maxPeriodsPerDay;
            if (minDaysNeeded > workingDays) {
                throw new RuntimeException(
                        "Teacher ID " + entry.getKey() + " has " + entry.getValue()
                                + " periods per week, which needs at least " + minDaysNeeded
                                + " days at " + maxPeriodsPerDay + " periods/day, but only "
                                + workingDays + " working days exist.");
            }
        }

        Map<Long, Integer> classTeacherSectionCount = new HashMap<>();
        Set<String> sectionsInScope = ClassTeacherSupport.sectionsInScope(assignments);
        Map<Long, Teacher> teacherMap = ClassTeacherSupport.teachersById(teachers);

        for (ClassTeacherAssignment assignment : classTeachers) {
            if (assignment.getTeacherId() == null) {
                continue;
            }
            String sectionKey = ClassTeacherFirstPeriodConstraint.sectionKey(
                    assignment.getClassId(),
                    assignment.getSectionId());
            if (!sectionsInScope.contains(sectionKey)) {
                continue;
            }

            int count = classTeacherSectionCount.merge(assignment.getTeacherId(), 1, Integer::sum);
            if (count > 1) {
                throw new RuntimeException(
                        ClassTeacherSupport.teacherDisplayName(
                                teacherMap.get(assignment.getTeacherId()),
                                assignment.getTeacherId())
                                + " is class teacher for more than one section in this generation. "
                                + "Assign only one class/section per class teacher.");
            }
        }

        for (ClassTeacherAssignment assignment : classTeachers) {
            String sectionKey = ClassTeacherFirstPeriodConstraint.sectionKey(
                    assignment.getClassId(),
                    assignment.getSectionId());
            if (!sectionsInScope.contains(sectionKey)) {
                continue;
            }

            int classTeacherPeriods = ClassTeacherSupport.totalPeriodsInSection(
                    assignments,
                    assignment.getClassId(),
                    assignment.getSectionId(),
                    assignment.getTeacherId());

            if (classTeacherPeriods <= 0) {
                continue;
            }

            if (classTeacherPeriods < workingDays) {
                String teacherName = ClassTeacherSupport.teacherDisplayName(
                        teacherMap.get(assignment.getTeacherId()),
                        assignment.getTeacherId());
                throw new RuntimeException(
                        teacherName + " is class teacher for section " + sectionKey
                                + " but has only " + classTeacherPeriods
                                + " total periods/week in that class (all subjects combined). "
                                + "For first period each day, assign at least " + workingDays
                                + " periods/week for that teacher in this class on the Assignments page "
                                + "(add " + (workingDays - classTeacherPeriods) + " more).");
            }
        }

        Set<String> seenAssignmentKeys = new HashSet<>();
        for (TeachingAssignment assignment : assignments) {
            String key = assignment.getClassId() + ":" + assignment.getSectionId()
                    + ":" + assignment.getSubjectId() + ":" + assignment.getTeacherId();
            if (!seenAssignmentKeys.add(key) && assignment.getPeriodsPerWeek() != null) {
                // duplicate rows are allowed; no-op
            }
        }
    }

    /**
     * When regenerating one class/section, existing entries from other classes lock teacher slots.
     * Fail early if a teacher cannot fit their in-scope periods around those locks.
     */
    public static void validateWithLockedEntries(
            List<Activity> activities,
            List<Slot> slots,
            List<TimetableEntry> lockedEntries) {

        if (lockedEntries.isEmpty() || activities.isEmpty()) {
            return;
        }

        long availableSlots = slots.stream().filter(slot -> !slot.isBreak()).count();

        Map<Long, Long> lockedByTeacher = lockedEntries.stream()
                .filter(entry -> entry.getTeacherId() != null)
                .collect(Collectors.groupingBy(TimetableEntry::getTeacherId, Collectors.counting()));

        Map<Long, Long> toPlaceByTeacher = activities.stream()
                .filter(activity -> activity.getTeacherId() != null)
                .collect(Collectors.groupingBy(Activity::getTeacherId, Collectors.counting()));

        for (Map.Entry<Long, Long> entry : toPlaceByTeacher.entrySet()) {
            Long teacherId = entry.getKey();
            long toPlace = entry.getValue();
            long alreadyLocked = lockedByTeacher.getOrDefault(teacherId, 0L);
            long freeSlots = availableSlots - alreadyLocked;

            if (toPlace > freeSlots) {
                throw new RuntimeException(
                        "Teacher ID " + teacherId + " needs " + toPlace
                                + " more period(s) in this generation but only " + freeSlots
                                + " slot(s) remain after other classes are kept ("
                                + alreadyLocked + " already scheduled elsewhere). "
                                + "Generate all classes together, or reduce this teacher's assignments.");
            }
        }
    }
}
