package com.school.timetable.service;

import com.school.timetable.dto.TimetableGenerationRequest;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;

public interface TimetableGenerationService {

    List<TimetableEntry> generateForSchool(Long schoolId, TimetableGenerationRequest request);
}
