package com.school.timetable.controller;

import com.school.timetable.dto.TeacherUnavailabilityDTO;
import com.school.timetable.service.TeacherUnavailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher-unavailability")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TeacherUnavailabilityController {

    private final TeacherUnavailabilityService service;

    @PostMapping
    public TeacherUnavailabilityDTO create(@RequestBody TeacherUnavailabilityDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public TeacherUnavailabilityDTO update(
            @PathVariable Long id,
            @RequestBody TeacherUnavailabilityDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/teacher/{teacherId}")
    public List<TeacherUnavailabilityDTO> getByTeacher(@PathVariable Long teacherId) {
        return service.getByTeacher(teacherId);
    }
}
