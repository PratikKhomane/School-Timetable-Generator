package com.school.timetable.repository;

import com.school.timetable.entity.TeacherPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherPreferenceRepository
        extends JpaRepository<TeacherPreference, Long> {

    List<TeacherPreference> findByTeacherId(Long teacherId);

}