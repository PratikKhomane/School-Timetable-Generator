package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

/**
 * Hard constraint that prevents any activity from being scheduled
 * into a slot that is marked as a break (e.g. lunch period).
 */
public class BreakSlotConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        if (slot.isBreak()) {
            return false;
        }

        return true;
    }
}

