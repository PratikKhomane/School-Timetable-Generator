package com.school.timetable.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.school.timetable.entity.School;

public interface SchoolRepository extends JpaRepository<School, Long> {

}