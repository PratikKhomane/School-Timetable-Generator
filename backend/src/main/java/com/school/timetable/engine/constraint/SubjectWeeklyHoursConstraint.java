package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.SubjectTeachingLoad;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ensures scheduled periods for (class, section, subject) do not exceed configured weekly hours.
 */
public class SubjectWeeklyHoursConstraint implements Constraint {

    private final Map<ClassSectionSubjectKey, Integer> maxHours = new HashMap<>();

    public SubjectWeeklyHoursConstraint(List<SubjectTeachingLoad> loads) {
        if (loads == null) {
            return;
        }
        for (SubjectTeachingLoad load : loads) {
            if (load.getWeeklyHours() == null) {
                continue;
            }
            maxHours.put(
                    new ClassSectionSubjectKey(
                            load.getClassId(),
                            load.getSectionId(),
                            load.getSubjectId()),
                    load.getWeeklyHours());
        }
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        ClassSectionSubjectKey key = new ClassSectionSubjectKey(
                activity.getClassId(),
                activity.getSectionId(),
                activity.getSubjectId());

        Integer max = maxHours.get(key);
        if (max == null || max <= 0) {
            return true;
        }

        long alreadyScheduled = timetable.stream()
                .filter(entry ->
                        entry.getActivity().getClassId().equals(activity.getClassId())
                                && entry.getActivity().getSectionId().equals(activity.getSectionId())
                                && entry.getActivity().getSubjectId().equals(activity.getSubjectId()))
                .count();

        return alreadyScheduled + 1 <= max;
    }

    private record ClassSectionSubjectKey(Long classId, Long sectionId, Long subjectId) {
    }
}
