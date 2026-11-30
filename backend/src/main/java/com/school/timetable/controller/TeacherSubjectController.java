package com.school.timetable.controller;

import com.school.timetable.service.TeacherSubjectService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher-subjects")
public class TeacherSubjectController {

    private final TeacherSubjectService service;

    public TeacherSubjectController(TeacherSubjectService service) {
        this.service = service;
    }

    @PostMapping("/assign")
    public void assign(@RequestParam Long teacherId,
                       @RequestParam Long subjectId) {

        service.assignSubject(teacherId, subjectId);
    }
}