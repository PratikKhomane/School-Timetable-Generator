package com.school.timetable.controller;

import com.school.timetable.dto.TimetableGridCell;
import com.school.timetable.service.TimetableQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
public class TimetableGridController {

    private final TimetableQueryService timetableQueryService;

    @GetMapping("/school/{schoolId}")
    public Map<Integer, Map<Integer, List<TimetableGridCell>>> schoolGrid(
            @PathVariable Long schoolId) {

        return timetableQueryService.getSchoolDayGrid(schoolId);
    }

    @GetMapping("/class/{classId}/section/{sectionId}")
    public Map<Integer, Map<Integer, TimetableGridCell>> classGrid(
            @PathVariable Long classId,
            @PathVariable Long sectionId) {

        return timetableQueryService.getClassGrid(classId, sectionId);
    }

    @GetMapping("/teacher/{teacherId}")
    public Map<Integer, Map<Integer, TimetableGridCell>> teacherGrid(
            @PathVariable Long teacherId) {

        return timetableQueryService.getTeacherGrid(teacherId);
    }

    @GetMapping("/room/{roomId}")
    public Map<Integer, Map<Integer, TimetableGridCell>> roomGrid(
            @PathVariable Long roomId) {

        return timetableQueryService.getRoomGrid(roomId);
    }
}