package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.TeacherSubject;
import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.repository.TeacherSubjectRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TeacherSubjectConstraint implements Constraint {

    private final Set<String> allowedPairs;

    public TeacherSubjectConstraint(TeacherSubjectRepository repository,
                                    List<TeachingAssignment> assignments) {
        allowedPairs = new HashSet<>();
        for (TeacherSubject mapping : repository.findAll()) {
            allowedPairs.add(pairKey(mapping.getTeacherId(), mapping.getSubjectId()));
        }
        if (assignments != null) {
            for (TeachingAssignment assignment : assignments) {
                allowedPairs.add(pairKey(assignment.getTeacherId(), assignment.getSubjectId()));
            }
        }
    }

    @Override
    public boolean isValid(Activity activity,
                           Slot slot,
                           List<TimetableEntry> timetable) {

        if (allowedPairs.isEmpty()) {
            return true;
        }

        return allowedPairs.contains(
                pairKey(activity.getTeacherId(), activity.getSubjectId()));
    }

    private static String pairKey(Long teacherId, Long subjectId) {
        return teacherId + ":" + subjectId;
    }
}