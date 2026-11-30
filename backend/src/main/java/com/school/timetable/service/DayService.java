package com.school.timetable.service;

import com.school.timetable.dto.DayDTO;

import java.util.List;

public interface DayService {

    DayDTO createDay(DayDTO dto);

    List<DayDTO> getDaysBySchool(Long schoolId);

    DayDTO updateDay(Long id, DayDTO dto);

    void deleteDay(Long id);
}
