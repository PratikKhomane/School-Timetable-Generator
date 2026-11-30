package com.school.timetable.service.impl;

import com.school.timetable.dto.PeriodDTO;
import com.school.timetable.entity.Period;
import com.school.timetable.repository.PeriodRepository;
import com.school.timetable.service.PeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeriodServiceImpl implements PeriodService {

    private final PeriodRepository repository;

    @Override
    public PeriodDTO createPeriod(PeriodDTO dto) {

        Period period = Period.builder()
                .schoolId(dto.getSchoolId())
                .name(dto.getName())
                .startTime(dto.getStartTime() != null ? dto.getStartTime() : "")
                .endTime(dto.getEndTime() != null ? dto.getEndTime() : "")
                .orderIndex(dto.getOrderIndex())
                .breakPeriod(dto.getBreakPeriod())
                .build();

        Period saved = repository.save(period);
        return toDto(saved);
    }

    @Override
    public List<PeriodDTO> getPeriods(Long schoolId) {

        return repository.findBySchoolIdOrderByOrderIndex(schoolId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PeriodDTO updatePeriod(Long id, PeriodDTO dto) {

        Period period = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Period not found: " + id));

        period.setName(dto.getName());
        period.setStartTime(dto.getStartTime() != null ? dto.getStartTime() : "");
        period.setEndTime(dto.getEndTime() != null ? dto.getEndTime() : "");
        period.setOrderIndex(dto.getOrderIndex());
        period.setBreakPeriod(dto.getBreakPeriod());

        return toDto(repository.save(period));
    }

    @Override
    public void deletePeriod(Long id) {
        repository.deleteById(id);
    }

    private PeriodDTO toDto(Period period) {
        PeriodDTO dto = new PeriodDTO();
        dto.setId(period.getId());
        dto.setSchoolId(period.getSchoolId());
        dto.setName(period.getName());
        dto.setStartTime(period.getStartTime());
        dto.setEndTime(period.getEndTime());
        dto.setOrderIndex(period.getOrderIndex());
        dto.setBreakPeriod(period.getBreakPeriod());
        return dto;
    }
}
