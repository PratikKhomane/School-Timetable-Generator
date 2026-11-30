package com.school.timetable.engine.placement;

import com.school.timetable.engine.constraint.ClassTeacherFirstPeriodConstraint;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reserves the first teaching period of each day for class teachers before backtracking.
 * Only applies to sections where the class teacher has teaching assignments in that class.
 */
@Component
public class ClassTeacherFirstPeriodPlacer {

    public record PlacementResult(List<TimetableEntry> reserved, List<Activity> remaining) {
    }

    public PlacementResult reserve(
            List<Activity> activities,
            List<Slot> slots,
            Map<String, Long> classTeacherBySection,
            int firstTeachingPeriodIndex) {
        return reserve(activities, slots, classTeacherBySection, firstTeachingPeriodIndex, List.of());
    }

    public PlacementResult reserve(
            List<Activity> activities,
            List<Slot> slots,
            Map<String, Long> classTeacherBySection,
            int firstTeachingPeriodIndex,
            List<TimetableEntry> existingLocked) {

        if (activities.isEmpty() || classTeacherBySection.isEmpty()) {
            return new PlacementResult(List.of(), new ArrayList<>(activities));
        }

        List<TimetableEntry> reserved = new ArrayList<>();
        List<Activity> remaining = new ArrayList<>(activities);

        List<Integer> workingDays = slots.stream()
                .filter(slot -> !slot.isBreak())
                .map(Slot::getDay)
                .distinct()
                .sorted()
                .toList();

        Map<String, List<Activity>> activitiesBySection = remaining.stream()
                .collect(Collectors.groupingBy(
                        activity -> ClassTeacherFirstPeriodConstraint.sectionKey(
                                activity.getClassId(),
                                activity.getSectionId()),
                        LinkedHashMap::new,
                        Collectors.toCollection(ArrayList::new)));

        for (Map.Entry<String, Long> assignment : classTeacherBySection.entrySet()) {
            String sectionKey = assignment.getKey();
            Long classTeacherId = assignment.getValue();
            List<Activity> sectionPool = activitiesBySection.getOrDefault(sectionKey, List.of());

            List<Activity> classTeacherPool = sectionPool.stream()
                    .filter(activity -> classTeacherId.equals(activity.getTeacherId()))
                    .collect(Collectors.toCollection(ArrayList::new));

            if (classTeacherPool.isEmpty()) {
                continue;
            }

            int daysToReserve = Math.min(workingDays.size(), classTeacherPool.size());

            for (int dayIndex = 0; dayIndex < daysToReserve; dayIndex++) {
                int day = workingDays.get(dayIndex);
                Slot targetSlot = findFirstTeachingSlot(slots, day, firstTeachingPeriodIndex);
                if (targetSlot == null) {
                    continue;
                }

                if (isTeacherBusy(reserved, existingLocked, classTeacherId, day, firstTeachingPeriodIndex)) {
                    continue;
                }

                if (isSectionBusy(reserved, existingLocked, sectionKey, day, firstTeachingPeriodIndex)) {
                    continue;
                }

                Activity chosen = pickActivity(classTeacherPool, day, sectionKey, reserved);
                if (chosen == null) {
                    break;
                }

                classTeacherPool.remove(chosen);
                remaining.remove(chosen);
                reserved.add(new TimetableEntry(chosen, targetSlot));
            }
        }

        return new PlacementResult(reserved, remaining);
    }

    private Slot findFirstTeachingSlot(List<Slot> slots, int day, int firstTeachingPeriodIndex) {
        return slots.stream()
                .filter(slot -> slot.getDay() == day
                        && slot.getPeriod() == firstTeachingPeriodIndex
                        && !slot.isBreak())
                .findFirst()
                .orElse(null);
    }

    private boolean isTeacherBusy(List<TimetableEntry> reserved,
                                  List<TimetableEntry> existingLocked,
                                  Long teacherId,
                                  int day,
                                  int period) {
        return matchesSlot(reserved, teacherId, day, period)
                || matchesSlot(existingLocked, teacherId, day, period);
    }

    private boolean isSectionBusy(List<TimetableEntry> reserved,
                                  List<TimetableEntry> existingLocked,
                                  String sectionKey,
                                  int day,
                                  int period) {
        return matchesSectionSlot(reserved, sectionKey, day, period)
                || matchesSectionSlot(existingLocked, sectionKey, day, period);
    }

    private boolean matchesSlot(List<TimetableEntry> entries,
                                Long teacherId,
                                int day,
                                int period) {
        return entries.stream()
                .anyMatch(entry -> teacherId.equals(entry.getTeacherId())
                        && entry.getDay() == day
                        && entry.getPeriod() == period);
    }

    private boolean matchesSectionSlot(List<TimetableEntry> entries,
                                       String sectionKey,
                                       int day,
                                       int period) {
        return entries.stream()
                .anyMatch(entry -> sectionKey.equals(ClassTeacherFirstPeriodConstraint.sectionKey(
                                entry.getClassId(),
                                entry.getActivity().getSectionId()))
                        && entry.getDay() == day
                        && entry.getPeriod() == period);
    }

    private Activity pickActivity(List<Activity> pool,
                                  int day,
                                  String sectionKey,
                                  List<TimetableEntry> reserved) {
        if (pool.isEmpty()) {
            return null;
        }

        Set<Long> subjectsOnDay = reserved.stream()
                .filter(entry -> sectionKey.equals(ClassTeacherFirstPeriodConstraint.sectionKey(
                        entry.getClassId(),
                        entry.getActivity().getSectionId())))
                .filter(entry -> entry.getDay() == day)
                .map(TimetableEntry::getSubjectId)
                .collect(Collectors.toCollection(HashSet::new));

        Map<Long, Long> subjectCounts = pool.stream()
                .collect(Collectors.groupingBy(Activity::getSubjectId, Collectors.counting()));

        return pool.stream()
                .filter(activity -> !subjectsOnDay.contains(activity.getSubjectId()))
                .max(Comparator.comparingLong(activity ->
                        subjectCounts.getOrDefault(activity.getSubjectId(), 0L)))
                .or(() -> pool.stream()
                        .max(Comparator.comparingLong(activity ->
                                subjectCounts.getOrDefault(activity.getSubjectId(), 0L))))
                .orElse(pool.get(0));
    }
}
