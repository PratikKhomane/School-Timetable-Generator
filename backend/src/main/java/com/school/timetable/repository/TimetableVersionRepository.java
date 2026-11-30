package com.school.timetable.repository;

import com.school.timetable.entity.TimetableVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TimetableVersionRepository extends JpaRepository<TimetableVersion, Long> {

    Optional<TimetableVersion> findFirstByOrderByCreatedAtDesc();
}

