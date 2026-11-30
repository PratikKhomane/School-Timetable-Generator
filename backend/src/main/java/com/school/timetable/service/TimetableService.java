package com.school.timetable.service;

import com.school.timetable.dto.TimetableDTO;

import java.util.List;

public interface TimetableService {

    TimetableDTO create(TimetableDTO dto);

    List<TimetableDTO> getBySchool(Long schoolId);

}