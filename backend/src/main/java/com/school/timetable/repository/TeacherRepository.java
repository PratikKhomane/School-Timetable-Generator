package com.school.timetable.repository;

import com.school.timetable.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    List<Teacher> findBySchoolId(Long schoolId);
}