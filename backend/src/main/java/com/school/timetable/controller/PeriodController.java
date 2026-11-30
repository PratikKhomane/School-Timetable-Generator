package com.school.timetable.controller;

import com.school.timetable.dto.PeriodDTO;
import com.school.timetable.service.PeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periods")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PeriodController {

    private final PeriodService service;

    @PostMapping
    public PeriodDTO create(@RequestBody PeriodDTO dto) {
        return service.createPeriod(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<PeriodDTO> get(@PathVariable Long schoolId) {
        return service.getPeriods(schoolId);
    }

    @PutMapping("/{id}")
    public PeriodDTO update(@PathVariable Long id, @RequestBody PeriodDTO dto) {
        return service.updatePeriod(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deletePeriod(id);
    }
}
