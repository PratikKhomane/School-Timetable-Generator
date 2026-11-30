package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TeachingAssignment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hard constraint: a teacher's scheduled periods must not exceed their weekly capacity.
 * Capacity is the greater of configured weekly_work_hours and total assigned periods.
 */
public class TeacherTeachingLoadConstraint implements Constraint {

    private final Map<Long, Integer> teacherMaxHours = new HashMap<>();

    public TeacherTeachingLoadConstraint(List<Teacher> teachers,
                                         List<TeachingAssignment> assignments) {

        if (teachers != null) {
            for (Teacher teacher : teachers) {
                if (teacher.getId() != null && teacher.getWeeklyWorkHours() != null) {
                    teacherMaxHours.put(teacher.getId(), teacher.getWeeklyWorkHours());
                }
            }
        }

        Map<Long, Integer> derived = new HashMap<>();
        if (assignments != null) {
            for (TeachingAssignment assignment : assignments) {
                if (assignment.getTeacherId() != null && assignment.getPeriodsPerWeek() != null) {
                    derived.merge(assignment.getTeacherId(), assignment.getPeriodsPerWeek(), Integer::sum);
                }
            }
        }

        derived.forEach((teacherId, assigned) ->
                teacherMaxHours.merge(teacherId, assigned, Math::max));
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        Long teacherId = activity.getTeacherId();
        if (teacherId == null) {
            return true;
        }

        Integer max = teacherMaxHours.get(teacherId);
        if (max == null || max <= 0) {
            return true;
        }

        int alreadyScheduled = 0;
        for (TimetableEntry entry : timetable) {
            if (teacherId.equals(entry.getTeacherId())) {
                alreadyScheduled++;
                if (alreadyScheduled + 1 > max) {
                    return false;
                }
            }
        }
        return true;
    }
}
