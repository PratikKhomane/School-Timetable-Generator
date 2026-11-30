package com.school.timetable.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.school.timetable.dto.SchoolDTO;
import com.school.timetable.entity.School;
import com.school.timetable.service.SchoolService;

@RestController
@RequestMapping("/api/schools")
@CrossOrigin(origins = "*")
public class SchoolController {

    @Autowired
    private SchoolService schoolService;

    @PostMapping
    public School createSchool(@RequestBody SchoolDTO dto) {
        return schoolService.createSchool(dto);
    }

    @GetMapping
    public List<School> getAllSchools() {
        return schoolService.getAllSchools();
    }

    @PutMapping("/{id}")
    public School updateSchool(@PathVariable Long id, @RequestBody SchoolDTO dto) {
        return schoolService.updateSchool(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteSchool(@PathVariable Long id) {
        schoolService.deleteSchool(id);
    }
}
