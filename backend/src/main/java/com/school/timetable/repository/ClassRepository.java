package com.school.timetable.repository;

import com.school.timetable.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    List<ClassEntity> findBySchoolId(Long schoolId);
}