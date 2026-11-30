package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public class RoomTypeConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        // If activity does not require specific room
        if (activity.getRoomId() == null) {
            return true;
        }

        // Ensure correct room is used
        return activity.getRoomId().equals(slot.getRoomId());
    }
}