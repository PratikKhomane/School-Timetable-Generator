package com.school.timetable.repository;

import com.school.timetable.entity.Day;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DayRepository extends JpaRepository<Day, Long> {

    List<Day> findBySchoolIdOrderByOrderIndex(Long schoolId);

}