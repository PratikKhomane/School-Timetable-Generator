package com.school.timetable.controller;

import com.school.timetable.dto.SubstituteSuggestion;
import com.school.timetable.service.SubstituteTeacherService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/substitute")
public class SubstituteController {

    private final SubstituteTeacherService substituteService;

    public SubstituteController(SubstituteTeacherService substituteService) {
        this.substituteService = substituteService;
    }

    @GetMapping("/suggestions")
    public List<SubstituteSuggestion> suggest(
            @RequestParam Long schoolId,
            @RequestParam int day,
            @RequestParam int period,
            @RequestParam Long subjectId) {

        return substituteService.suggestTeachers(
                schoolId,
                day,
                period,
                subjectId
        );
    }
}