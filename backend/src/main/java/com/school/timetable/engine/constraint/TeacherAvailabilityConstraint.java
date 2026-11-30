package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public class TeacherAvailabilityConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        if (activity.getUnavailablePeriods() == null) {
            return true;
        }

        int slotIndex = slot.getDay() * 100 + slot.getPeriod();

        return !activity.getUnavailablePeriods().contains(slotIndex);
    }
}