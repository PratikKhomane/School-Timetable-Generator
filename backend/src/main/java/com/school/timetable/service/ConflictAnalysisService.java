package com.school.timetable.service;

import com.school.timetable.dto.ConflictReport;

import java.util.List;

public interface ConflictAnalysisService {

    List<ConflictReport> analyze(Long timetableId);

}