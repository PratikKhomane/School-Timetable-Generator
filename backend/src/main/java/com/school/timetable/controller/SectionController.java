package com.school.timetable.controller;

import com.school.timetable.dto.SectionDTO;
import com.school.timetable.service.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SectionController {

    private final SectionService sectionService;

    @PostMapping
    public SectionDTO create(@RequestBody SectionDTO dto) {
        return sectionService.createSection(dto);
    }

    @GetMapping("/class/{classId}")
    public List<SectionDTO> getByClass(@PathVariable Long classId) {
        return sectionService.getSectionsByClass(classId);
    }

    @PutMapping("/{id}")
    public SectionDTO update(@PathVariable Long id, @RequestBody SectionDTO dto) {
        return sectionService.updateSection(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        sectionService.deleteSection(id);
    }
}