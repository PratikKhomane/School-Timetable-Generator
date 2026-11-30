package com.school.timetable.controller;

import com.school.timetable.dto.TimetableSlotDTO;
import com.school.timetable.service.TimetableSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable-slots")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TimetableSlotController {

    private final TimetableSlotService service;

    @PostMapping
    public TimetableSlotDTO create(@RequestBody TimetableSlotDTO dto) {
        return service.create(dto);
    }

    @GetMapping("/timetable/{timetableId}")
    public List<TimetableSlotDTO> get(@PathVariable Long timetableId) {
        return service.getByTimetable(timetableId);
    }
}