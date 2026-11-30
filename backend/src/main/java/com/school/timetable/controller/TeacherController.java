package com.school.timetable.controller;

import com.school.timetable.dto.TeacherDTO;
import com.school.timetable.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    public TeacherDTO createTeacher(@RequestBody TeacherDTO dto) {
        return teacherService.createTeacher(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<TeacherDTO> getTeachersBySchool(@PathVariable Long schoolId) {
        return teacherService.getTeachersBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public TeacherDTO updateTeacher(@PathVariable Long id, @RequestBody TeacherDTO dto) {
        return teacherService.updateTeacher(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
    }
}