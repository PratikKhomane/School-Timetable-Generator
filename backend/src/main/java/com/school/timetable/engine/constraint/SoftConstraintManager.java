package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.ArrayList;
import java.util.List;

public class SoftConstraintManager {

    private final List<SoftConstraint> constraints = new ArrayList<>();

    public void addConstraint(SoftConstraint constraint) {
        constraints.add(constraint);
    }

    public int calculatePenalty(
            Activity activity,
            Slot slot,
            List<TimetableEntry> timetable) {

        int totalPenalty = 0;

        for (SoftConstraint constraint : constraints) {
            totalPenalty += constraint.penalty(activity, slot, timetable);
        }

        return totalPenalty;
    }
}