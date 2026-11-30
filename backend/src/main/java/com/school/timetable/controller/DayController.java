package com.school.timetable.controller;

import com.school.timetable.dto.DayDTO;
import com.school.timetable.service.DayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/days")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DayController {

    private final DayService dayService;

    @PostMapping
    public DayDTO create(@RequestBody DayDTO dto) {
        return dayService.createDay(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<DayDTO> getDays(@PathVariable Long schoolId) {
        return dayService.getDaysBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public DayDTO update(@PathVariable Long id, @RequestBody DayDTO dto) {
        return dayService.updateDay(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        dayService.deleteDay(id);
    }
}
