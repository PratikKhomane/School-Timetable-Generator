package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.ArrayList;
import java.util.List;

public class ConstraintManager {

    private final List<Constraint> constraints = new ArrayList<>();

    public void addConstraint(Constraint constraint) {
        constraints.add(constraint);
    }

    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        for (Constraint constraint : constraints) {

            if (!constraint.isValid(activity, slot, timetable)) {
                return false;
            }
        }

        return true;
    }

    public String firstFailureName(Activity activity, Slot slot, List<TimetableEntry> timetable) {
        for (Constraint constraint : constraints) {
            if (!constraint.isValid(activity, slot, timetable)) {
                return constraint.getClass().getSimpleName();
            }
        }
        return null;
    }
}