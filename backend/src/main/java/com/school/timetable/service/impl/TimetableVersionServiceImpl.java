package com.school.timetable.service.impl;

import com.school.timetable.entity.AcademicYear;
import com.school.timetable.entity.Term;
import com.school.timetable.entity.TimetableVersion;
import com.school.timetable.repository.AcademicYearRepository;
import com.school.timetable.repository.TermRepository;
import com.school.timetable.repository.TimetableVersionRepository;
import com.school.timetable.service.TimetableVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TimetableVersionServiceImpl implements TimetableVersionService {

    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final TimetableVersionRepository versionRepository;

    @Override
    public TimetableVersion createVersion(String name) {

        AcademicYear year = academicYearRepository.findByActiveTrue()
                .orElseThrow(() -> new IllegalStateException("No active academic year configured"));

        Term term = termRepository.findByAcademicYearId(year.getId())
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No term configured for academic year " + year.getYearName()));

        TimetableVersion version = TimetableVersion.builder()
                .name(name)
                .academicYearId(year.getId())
                .termId(term.getId())
                .createdAt(LocalDateTime.now())
                .build();

        return versionRepository.save(version);
    }

    @Override
    public TimetableVersion getActiveVersion() {

        return versionRepository.findFirstByOrderByCreatedAtDesc()
                .orElseThrow(() -> new IllegalStateException("No timetable version exists yet"));
    }
}

