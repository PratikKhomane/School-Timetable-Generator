package com.school.timetable.repository;

import com.school.timetable.entity.WorkingDayConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkingDayConfigRepository extends JpaRepository<WorkingDayConfig, Long> {

    List<WorkingDayConfig> findBySchoolIdOrderByDayOfWeekAsc(Long schoolId);
}

