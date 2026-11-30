package com.school.timetable.controller;

import com.school.timetable.dto.ConflictReport;
import com.school.timetable.service.ConflictAnalysisService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable/conflicts")
public class ConflictController {

    private final ConflictAnalysisService conflictService;

    public ConflictController(
            ConflictAnalysisService conflictService) {
        this.conflictService = conflictService;
    }

    @GetMapping
    public List<ConflictReport> analyze(
            @RequestParam Long timetableId) {

        return conflictService.analyze(timetableId);
    }
}