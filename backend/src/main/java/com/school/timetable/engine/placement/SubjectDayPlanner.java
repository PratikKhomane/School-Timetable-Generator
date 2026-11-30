package com.school.timetable.engine.placement;

import com.school.timetable.engine.constraint.SubjectOncePerDayConstraint;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Pre-assigns weekdays to activities grouped by class/section/subject so that
 * "once per day" subjects are spread before period-level search runs.
 */
@Component
public class SubjectDayPlanner {

    public Map<Activity, Integer> planDays(
            List<Activity> activities,
            List<Slot> teachingSlots,
            List<TimetableEntry> lockedEntries,
            int workingDays) {
        return planDays(activities, teachingSlots, lockedEntries, workingDays, Map.of());
    }

    public Map<Activity, Integer> planDays(
            List<Activity> activities,
            List<Slot> teachingSlots,
            List<TimetableEntry> lockedEntries,
            int workingDays,
            Map<Long, Integer> subjectPriorities) {

        Map<Activity, Integer> plan = new IdentityHashMap<>();
        if (activities.isEmpty()) {
            return plan;
        }

        List<Integer> dayIndices = teachingSlots.stream()
                .map(Slot::getDay)
                .distinct()
                .sorted()
                .toList();

        Map<String, List<Activity>> groups = activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> SubjectOncePerDayConstraint.subjectKey(
                                activity.getClassId(),
                                activity.getSectionId(),
                                activity.getSubjectId()),
                        LinkedHashMap::new,
                        Collectors.toCollection(ArrayList::new)));

        Map<String, Map<Integer, Integer>> existingCountByGroupDay = buildExistingCounts(lockedEntries);

        List<Map.Entry<String, List<Activity>>> orderedGroups = groups.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<String, List<Activity>> entry) ->
                                groupPriority(entry.getValue(), subjectPriorities))
                        .thenComparingInt(entry -> -entry.getValue().size())
                        .thenComparing(Map.Entry::getKey))
                .toList();

        for (Map.Entry<String, List<Activity>> groupEntry : orderedGroups) {
            String groupKey = groupEntry.getKey();
            List<Activity> groupActivities = new ArrayList<>(groupEntry.getValue());
            int maxPerDay = groupActivities.size() <= workingDays ? 1 : 2;
            Map<Integer, Integer> countOnDay =
                    new HashMap<>(existingCountByGroupDay.getOrDefault(groupKey, Map.of()));

            if (!assignGroupDays(groupActivities, 0, dayIndices, maxPerDay, countOnDay, plan, lockedEntries)) {
                plan.clear();
                return plan;
            }
        }

        return plan;
    }

    private boolean assignGroupDays(
            List<Activity> groupActivities,
            int index,
            List<Integer> dayIndices,
            int maxPerDay,
            Map<Integer, Integer> countOnDay,
            Map<Activity, Integer> plan,
            List<TimetableEntry> lockedEntries) {

        if (index >= groupActivities.size()) {
            return true;
        }

        Activity activity = groupActivities.get(index);
        List<Integer> candidateDays = orderedCandidateDays(activity, dayIndices, countOnDay, maxPerDay, lockedEntries);

        for (int day : candidateDays) {
            countOnDay.merge(day, 1, Integer::sum);
            plan.put(activity, day);

            if (assignGroupDays(
                    groupActivities,
                    index + 1,
                    dayIndices,
                    maxPerDay,
                    countOnDay,
                    plan,
                    lockedEntries)) {
                return true;
            }

            plan.remove(activity);
            countOnDay.merge(day, -1, Integer::sum);
            if (countOnDay.get(day) <= 0) {
                countOnDay.remove(day);
            }
        }
        return false;
    }

    private List<Integer> orderedCandidateDays(
            Activity activity,
            List<Integer> dayIndices,
            Map<Integer, Integer> countOnDay,
            int maxPerDay,
            List<TimetableEntry> lockedEntries) {

        Long teacherId = activity.getTeacherId();
        return dayIndices.stream()
                .filter(day -> countOnDay.getOrDefault(day, 0) < maxPerDay)
                .sorted(Comparator
                        .comparingInt((Integer day) -> countOnDay.getOrDefault(day, 0))
                        .thenComparingInt((Integer day) -> teacherLoadOnDay(teacherId, day, lockedEntries))
                        .thenComparingInt((Integer day) -> day))
                .toList();
    }

    private Map<String, Map<Integer, Integer>> buildExistingCounts(List<TimetableEntry> lockedEntries) {
        Map<String, Map<Integer, Integer>> counts = new HashMap<>();
        for (TimetableEntry entry : lockedEntries) {
            String key = SubjectOncePerDayConstraint.subjectKey(
                    entry.getClassId(),
                    entry.getActivity().getSectionId(),
                    entry.getSubjectId());
            counts.computeIfAbsent(key, ignored -> new HashMap<>())
                    .merge(entry.getDay(), 1, Integer::sum);
        }
        return counts;
    }

    private int teacherLoadOnDay(Long teacherId, int day, List<TimetableEntry> lockedEntries) {
        if (teacherId == null) {
            return 0;
        }
        return (int) lockedEntries.stream()
                .filter(entry -> teacherId.equals(entry.getTeacherId()))
                .filter(entry -> entry.getDay() == day)
                .count();
    }

    private int groupPriority(List<Activity> group, Map<Long, Integer> subjectPriorities) {
        if (group.isEmpty()) {
            return 50;
        }
        Long subjectId = group.get(0).getSubjectId();
        return subjectPriorities.getOrDefault(subjectId, 50);
    }
}
