package com.school.timetable.controller;

import com.school.timetable.dto.TimetableDTO;
import com.school.timetable.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetables")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TimetableController {

    private final TimetableService service;

    @PostMapping
    public TimetableDTO create(@RequestBody TimetableDTO dto) {
        return service.create(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<TimetableDTO> get(@PathVariable Long schoolId) {
        return service.getBySchool(schoolId);
    }
    
 
}