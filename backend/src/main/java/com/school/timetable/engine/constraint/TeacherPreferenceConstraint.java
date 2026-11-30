package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.TeacherPreference;
import com.school.timetable.repository.TeacherPreferenceRepository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TeacherPreferenceConstraint implements SoftConstraint {

    private final Map<Long, List<TeacherPreference>> preferencesByTeacher;

    public TeacherPreferenceConstraint(
            TeacherPreferenceRepository repository) {
        this.preferencesByTeacher = repository.findAll().stream()
                .collect(Collectors.groupingBy(TeacherPreference::getTeacherId));
    }

    @Override
    public int penalty(Activity activity,
                       Slot slot,
                       List<TimetableEntry> timetable) {

        int penalty = 0;

        List<TeacherPreference> preferences = preferencesByTeacher.getOrDefault(
                activity.getTeacherId(),
                Collections.emptyList());

        for (TeacherPreference pref : preferences) {

            if (pref.getDayOfWeek() != null
                    && pref.getDayOfWeek() == slot.getDay()) {

                penalty += 20;
            }

            if (pref.getPeriodIndex() != null
                    && pref.getPeriodIndex() == slot.getPeriod()) {

                penalty += 20;
            }
        }

        return penalty;
    }
}