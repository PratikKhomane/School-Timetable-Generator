package com.school.timetable.controller;

import com.school.timetable.dto.SubjectDTO;
import com.school.timetable.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SubjectController {

    private final SubjectService subjectService;

    @PostMapping
    public SubjectDTO create(@RequestBody SubjectDTO dto) {
        return subjectService.createSubject(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<SubjectDTO> getBySchool(@PathVariable Long schoolId) {
        return subjectService.getSubjectsBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public SubjectDTO update(@PathVariable Long id, @RequestBody SubjectDTO dto) {
        return subjectService.updateSubject(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        subjectService.deleteSubject(id);
    }
}