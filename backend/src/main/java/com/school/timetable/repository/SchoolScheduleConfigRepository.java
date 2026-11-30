package com.school.timetable.repository;

import com.school.timetable.entity.SchoolScheduleConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchoolScheduleConfigRepository extends JpaRepository<SchoolScheduleConfig, Long> {

    Optional<SchoolScheduleConfig> findBySchoolId(Long schoolId);

}