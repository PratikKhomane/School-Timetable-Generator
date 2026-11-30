package com.school.timetable.service.impl;

import com.school.timetable.dto.DayDTO;
import com.school.timetable.entity.Day;
import com.school.timetable.repository.DayRepository;
import com.school.timetable.service.DayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DayServiceImpl implements DayService {

    private final DayRepository dayRepository;

    @Override
    public DayDTO createDay(DayDTO dto) {

        Day day = Day.builder()
                .schoolId(dto.getSchoolId())
                .name(dto.getName())
                .orderIndex(dto.getOrderIndex())
                .workingDay(dto.getWorkingDay())
                .periodsPerDay(dto.getPeriodsPerDay())
                .build();

        Day saved = dayRepository.save(day);
        return toDto(saved);
    }

    @Override
    public List<DayDTO> getDaysBySchool(Long schoolId) {

        return dayRepository.findBySchoolIdOrderByOrderIndex(schoolId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public DayDTO updateDay(Long id, DayDTO dto) {

        Day day = dayRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Day not found: " + id));

        day.setName(dto.getName());
        day.setOrderIndex(dto.getOrderIndex());
        day.setWorkingDay(dto.getWorkingDay());
        day.setPeriodsPerDay(dto.getPeriodsPerDay());

        return toDto(dayRepository.save(day));
    }

    @Override
    public void deleteDay(Long id) {
        dayRepository.deleteById(id);
    }

    private DayDTO toDto(Day day) {
        DayDTO dto = new DayDTO();
        dto.setId(day.getId());
        dto.setSchoolId(day.getSchoolId());
        dto.setName(day.getName());
        dto.setOrderIndex(day.getOrderIndex());
        dto.setWorkingDay(day.getWorkingDay());
        dto.setPeriodsPerDay(day.getPeriodsPerDay());
        return dto;
    }
}
