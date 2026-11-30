package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public interface Constraint {

    boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable);

}