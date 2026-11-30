package com.school.timetable.controller;

import com.school.timetable.service.TimetableRegenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
public class TimetableRegenerationController {

    private final TimetableRegenerationService regenerationService;

    @PostMapping("/regenerate/{timetableId}")
    public void regenerate(@PathVariable Long timetableId) {

        regenerationService.regenerateUnlocked(timetableId);
    }
}