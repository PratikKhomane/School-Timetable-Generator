package com.school.timetable.controller;

import com.school.timetable.dto.ClassDTO;
import com.school.timetable.service.ClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClassController {

    private final ClassService classService;

    @PostMapping
    public ClassDTO create(@RequestBody ClassDTO dto) {
        return classService.createClass(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<ClassDTO> getBySchool(@PathVariable Long schoolId) {
        return classService.getClassesBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public ClassDTO update(@PathVariable Long id, @RequestBody ClassDTO dto) {
        return classService.updateClass(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        classService.deleteClass(id);
    }
}