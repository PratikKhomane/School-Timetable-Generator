package com.school.timetable.service;

import com.school.timetable.dto.PeriodDTO;

import java.util.List;

public interface PeriodService {

    PeriodDTO createPeriod(PeriodDTO dto);

    List<PeriodDTO> getPeriods(Long schoolId);

    PeriodDTO updatePeriod(Long id, PeriodDTO dto);

    void deletePeriod(Long id);
}
