package com.school.timetable.repository;

import com.school.timetable.entity.TeacherSubject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {

    List<TeacherSubject> findByTeacherId(Long teacherId);

    List<TeacherSubject> findBySubjectId(Long subjectId);

    boolean existsByTeacherIdAndSubjectId(Long teacherId, Long subjectId);
}