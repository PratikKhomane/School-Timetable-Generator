package com.school.timetable.repository;

import com.school.timetable.entity.ClassTeacherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassTeacherAssignmentRepository extends JpaRepository<ClassTeacherAssignment, Long> {

    Optional<ClassTeacherAssignment> findByClassIdAndSectionId(Long classId, Long sectionId);

    List<ClassTeacherAssignment> findByTeacherId(Long teacherId);

    List<ClassTeacherAssignment> findBySchoolId(Long schoolId);
}

