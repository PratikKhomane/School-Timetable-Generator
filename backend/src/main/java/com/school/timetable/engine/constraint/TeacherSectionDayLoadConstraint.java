package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Limits how many periods one teacher may teach in the same class/section on one day.
 * <ul>
 *   <li>Teacher teaches only one subject in that section → max 2 periods/day</li>
 *   <li>Teacher teaches two or more subjects in that section → max 3 periods/day
 *       (e.g. 2 of subject A + 1 of subject B)</li>
 * </ul>
 * Subject-level doubles are still capped separately by {@link SubjectOncePerDayConstraint}.
 */
public class TeacherSectionDayLoadConstraint implements Constraint {

    private static final int MAX_WHEN_SINGLE_SUBJECT = 2;
    private static final int MAX_WHEN_MULTI_SUBJECT = 3;

    /** teacherId:classId:sectionId → distinct subject count */
    private final Map<String, Integer> subjectsTaughtInSection = new HashMap<>();

    public TeacherSectionDayLoadConstraint(List<Activity> activities) {
        Map<String, Set<Long>> subjects = new HashMap<>();
        if (activities != null) {
            for (Activity activity : activities) {
                if (activity.getTeacherId() == null
                        || activity.getClassId() == null
                        || activity.getSectionId() == null
                        || activity.getSubjectId() == null) {
                    continue;
                }
                String key = teacherSectionKey(
                        activity.getTeacherId(),
                        activity.getClassId(),
                        activity.getSectionId());
                subjects.computeIfAbsent(key, ignored -> new HashSet<>())
                        .add(activity.getSubjectId());
            }
        }
        for (Map.Entry<String, Set<Long>> entry : subjects.entrySet()) {
            subjectsTaughtInSection.put(entry.getKey(), entry.getValue().size());
        }
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {
        Long teacherId = activity.getTeacherId();
        if (teacherId == null || activity.getClassId() == null || activity.getSectionId() == null) {
            return true;
        }

        int max = maxPeriodsForTeacherInSection(teacherId, activity.getClassId(), activity.getSectionId());
        int day = slot.getDay();
        int already = 0;
        for (TimetableEntry entry : timetable) {
            if (entry.getDay() != day) {
                continue;
            }
            if (!teacherId.equals(entry.getTeacherId())) {
                continue;
            }
            if (!activity.getClassId().equals(entry.getClassId())) {
                continue;
            }
            if (!activity.getSectionId().equals(entry.getActivity().getSectionId())) {
                continue;
            }
            already++;
            if (already + 1 > max) {
                return false;
            }
        }
        return true;
    }

    private int maxPeriodsForTeacherInSection(Long teacherId, Long classId, Long sectionId) {
        int subjectCount = subjectsTaughtInSection.getOrDefault(
                teacherSectionKey(teacherId, classId, sectionId), 1);
        return subjectCount >= 2 ? MAX_WHEN_MULTI_SUBJECT : MAX_WHEN_SINGLE_SUBJECT;
    }

    private static String teacherSectionKey(Long teacherId, Long classId, Long sectionId) {
        return teacherId + ":" + classId + ":" + sectionId;
    }
}
