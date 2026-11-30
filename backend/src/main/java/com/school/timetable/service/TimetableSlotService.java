package com.school.timetable.service;

import com.school.timetable.dto.TimetableSlotDTO;

import java.util.List;

public interface TimetableSlotService {

    TimetableSlotDTO create(TimetableSlotDTO dto);

    List<TimetableSlotDTO> getByTimetable(Long timetableId);

}