package com.school.timetable.controller;

import com.school.timetable.dto.TeacherWorkloadDTO;
import com.school.timetable.service.TeacherWorkloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workload")
@RequiredArgsConstructor
public class WorkloadController {

    private final TeacherWorkloadService teacherWorkloadService;

    @GetMapping("/school/{schoolId}")
    public List<TeacherWorkloadDTO> getWorkload(@PathVariable Long schoolId) {
        return teacherWorkloadService.getWorkload(schoolId);
    }
}