package com.school.timetable.engine.validation;

import com.school.timetable.engine.constraint.ClassTeacherFirstPeriodConstraint;
import com.school.timetable.entity.ClassTeacherAssignment;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TeachingAssignment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class ClassTeacherSupport {

    private ClassTeacherSupport() {
    }

    public static Set<String> sectionsInScope(List<TeachingAssignment> assignments) {
        return assignments.stream()
                .map(assignment -> ClassTeacherFirstPeriodConstraint.sectionKey(
                        assignment.getClassId(),
                        assignment.getSectionId()))
                .collect(Collectors.toSet());
    }

    /**
     * Total weekly periods the teacher teaches in this class/section (all subjects combined).
     */
    public static int totalPeriodsInSection(
            List<TeachingAssignment> assignments,
            Long classId,
            Long sectionId,
            Long teacherId) {

        if (classId == null || sectionId == null || teacherId == null) {
            return 0;
        }

        return assignments.stream()
                .filter(assignment -> classId.equals(assignment.getClassId()))
                .filter(assignment -> sectionId.equals(assignment.getSectionId()))
                .filter(assignment -> teacherId.equals(assignment.getTeacherId()))
                .mapToInt(assignment -> assignment.getPeriodsPerWeek() != null
                        ? assignment.getPeriodsPerWeek()
                        : 0)
                .sum();
    }

    public static Map<String, Long> effectiveClassTeachers(
            List<ClassTeacherAssignment> classTeachers,
            List<TeachingAssignment> assignments) {

        Set<String> scope = sectionsInScope(assignments);
        Map<String, Long> effective = new HashMap<>();

        for (ClassTeacherAssignment assignment : classTeachers) {
            if (assignment.getTeacherId() == null) {
                continue;
            }
            String sectionKey = ClassTeacherFirstPeriodConstraint.sectionKey(
                    assignment.getClassId(),
                    assignment.getSectionId());
            if (!scope.contains(sectionKey)) {
                continue;
            }
            int periods = totalPeriodsInSection(
                    assignments,
                    assignment.getClassId(),
                    assignment.getSectionId(),
                    assignment.getTeacherId());
            if (periods <= 0) {
                continue;
            }
            effective.put(sectionKey, assignment.getTeacherId());
        }
        return effective;
    }

    public static String teacherDisplayName(Teacher teacher, Long teacherId) {
        if (teacher == null) {
            return "Teacher ID " + teacherId;
        }
        String first = teacher.getFirstName() != null ? teacher.getFirstName().trim() : "";
        String last = teacher.getLastName() != null ? teacher.getLastName().trim() : "";
        String full = (first + " " + last).trim();
        return full.isEmpty() ? "Teacher ID " + teacherId : full;
    }

    public static Map<Long, Teacher> teachersById(List<Teacher> teachers) {
        if (teachers == null) {
            return Map.of();
        }
        return teachers.stream()
                .filter(teacher -> teacher.getId() != null)
                .collect(Collectors.toMap(Teacher::getId, teacher -> teacher, (a, b) -> a));
    }
}
