package com.school.timetable.controller;

import com.school.timetable.service.TimetableEditService;
import com.school.timetable.service.dto.TimetableMoveResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TimetableEditController {

    private final TimetableEditService timetableEditService;

    public static final class MoveRequest {
        public Long entryId;
        public Integer newDay;
        public Integer newPeriod;
    }

    @PostMapping("/move")
    public TimetableMoveResult move(@RequestBody MoveRequest request) {

        return timetableEditService.moveEntry(
                request.entryId,
                request.newDay,
                request.newPeriod
        );
    }
}

