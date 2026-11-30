package com.school.timetable.service;

import com.school.timetable.service.dto.TimetableMoveResult;

public interface TimetableEditService {

    TimetableMoveResult moveEntry(Long entryId, int newDay, int newPeriod);
}

