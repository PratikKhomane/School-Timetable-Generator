package com.school.timetable.controller;

import com.school.timetable.dto.ClassSubjectOfferingDTO;
import com.school.timetable.service.ClassSubjectOfferingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class-subjects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClassSubjectOfferingController {

    private final ClassSubjectOfferingService service;

    @PostMapping
    public ClassSubjectOfferingDTO add(@RequestBody ClassSubjectOfferingDTO dto) {
        return service.addOffering(dto);
    }

    @GetMapping("/class/{classId}")
    public List<ClassSubjectOfferingDTO> getByClass(@PathVariable Long classId) {
        return service.getOfferingsByClass(classId);
    }

    @PostMapping("/apply-template/{classId}")
    public List<ClassSubjectOfferingDTO> applyTemplate(@PathVariable Long classId) {
        return service.applyGradeTemplate(classId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.removeOffering(id);
    }
}
