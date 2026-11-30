package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public class TeacherConflictConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        for (TimetableEntry entry : timetable) {

            if (entry.getSlot().getDay() == slot.getDay()
                    && entry.getSlot().getPeriod() == slot.getPeriod()) {

                if (entry.getActivity().getTeacherId()
                        .equals(activity.getTeacherId())) {

                    return false;
                }
            }
        }

        return true;
    }
}