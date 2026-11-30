package com.school.timetable.controller;

import com.school.timetable.service.TimetableExportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/timetable/export")
public class TimetableExportController {

    private final TimetableExportService exportService;

    public TimetableExportController(
            TimetableExportService exportService) {

        this.exportService = exportService;
    }

    @GetMapping("/excel")
    public ResponseEntity<InputStreamResource> exportExcel(
            @RequestParam Long schoolId) {

        var stream = exportService.exportSchoolTimetable(schoolId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=timetable.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(stream));
    }

    @GetMapping("/excel/class")
    public ResponseEntity<InputStreamResource> exportClassExcel(
            @RequestParam Long schoolId,
            @RequestParam Long classId,
            @RequestParam Long sectionId) {

        var stream = exportService.exportClassTimetable(schoolId, classId, sectionId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=class-timetable.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(stream));
    }

    @GetMapping("/excel/teacher")
    public ResponseEntity<InputStreamResource> exportTeacherExcel(
            @RequestParam Long schoolId,
            @RequestParam Long teacherId) {

        var stream = exportService.exportTeacherTimetable(schoolId, teacherId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=teacher-timetable.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(stream));
    }
}
