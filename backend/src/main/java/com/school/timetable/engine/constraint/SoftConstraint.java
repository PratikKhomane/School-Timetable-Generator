package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public interface SoftConstraint {

    int penalty(Activity activity, Slot slot, List<TimetableEntry> timetable);

}