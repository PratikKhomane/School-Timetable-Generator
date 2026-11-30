package com.school.timetable.controller;

import com.school.timetable.dto.TimetableGenerationRequest;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.service.TimetableGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable-generator")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TimetableGenerationController {

    private final TimetableGenerationService timetableGenerationService;

    @PostMapping("/generate/{schoolId}")
    public List<TimetableEntry> generate(
            @PathVariable Long schoolId,
            @RequestBody(required = false) TimetableGenerationRequest request) {

        if (request == null) {
            request = new TimetableGenerationRequest();
        }

        return timetableGenerationService.generateForSchool(schoolId, request);
    }
}
