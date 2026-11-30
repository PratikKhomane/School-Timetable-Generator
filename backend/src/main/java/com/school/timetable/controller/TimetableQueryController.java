package com.school.timetable.controller;

import com.school.timetable.entity.TimetableEntry;
import com.school.timetable.repository.TimetableEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable/raw")
@RequiredArgsConstructor
public class TimetableQueryController {

    private final TimetableEntryRepository timetableEntryRepository;

    @GetMapping("/school/{schoolId}")
    public List<TimetableEntry> getSchoolTimetable(@PathVariable Long schoolId) {

        return timetableEntryRepository.findBySchoolId(schoolId);
    }

}