package com.school.timetable.repository;

import com.school.timetable.entity.TeacherUnavailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherUnavailabilityRepository extends JpaRepository<TeacherUnavailability, Long> {

    List<TeacherUnavailability> findBySchoolId(Long schoolId);

    List<TeacherUnavailability> findByTeacherId(Long teacherId);
}