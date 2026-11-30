package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public class RoomConflictConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        for (TimetableEntry entry : timetable) {

            if (entry.getSlot().getDay() == slot.getDay()
                    && entry.getSlot().getPeriod() == slot.getPeriod()) {

                if (entry.getSlot().getRoomId() != null
                        && entry.getSlot().getRoomId().equals(slot.getRoomId())) {

                    return false;
                }
            }
        }

        return true;
    }
}