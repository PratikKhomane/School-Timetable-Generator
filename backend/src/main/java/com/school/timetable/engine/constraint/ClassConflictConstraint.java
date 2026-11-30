package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public class ClassConflictConstraint implements Constraint {

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        for (TimetableEntry entry : timetable) {

            if (entry.getSlot().getDay() == slot.getDay()
                    && entry.getSlot().getPeriod() == slot.getPeriod()) {

                if (entry.getActivity().getClassId().equals(activity.getClassId())
                        && entry.getActivity().getSectionId().equals(activity.getSectionId())) {

                    return false;
                }
            }
        }

        return true;
    }
}
