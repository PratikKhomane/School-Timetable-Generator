package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

/**
 * Prefers spreading subjects across days. When a subject needs more than one period
 * on the same day, prefers days with fewer other subjects already scheduled.
 */
public class SubjectSpreadConstraint implements SoftConstraint {

    private final int sameDayPenalty;

    public SubjectSpreadConstraint(int sameDayPenalty) {
        this.sameDayPenalty = sameDayPenalty;
    }

    @Override
    public int penalty(
            Activity activity,
            Slot slot,
            List<TimetableEntry> timetable) {

        int penalty = 0;
        int day = slot.getDay();

        long sameSubjectOnDay = 0;
        for (TimetableEntry entry : timetable) {
            if (!entry.getActivity().getClassId().equals(activity.getClassId())) {
                continue;
            }
            if (!entry.getActivity().getSectionId().equals(activity.getSectionId())) {
                continue;
            }
            if (!entry.getActivity().getSubjectId().equals(activity.getSubjectId())) {
                continue;
            }
            if (entry.getSlot().getDay() == day) {
                sameSubjectOnDay++;
                penalty += sameDayPenalty;
            }
        }

        if (sameSubjectOnDay > 0) {
            long otherSubjectsOnDay = timetable.stream()
                    .filter(entry -> entry.getActivity().getClassId().equals(activity.getClassId()))
                    .filter(entry -> entry.getActivity().getSectionId().equals(activity.getSectionId()))
                    .filter(entry -> entry.getSlot().getDay() == day)
                    .filter(entry -> !entry.getActivity().getSubjectId().equals(activity.getSubjectId()))
                    .count();

            // Prefer double periods on days where fewer other subjects are already placed.
            penalty += (int) otherSubjectsOnDay * 25;
        }

        return penalty;
    }
}
