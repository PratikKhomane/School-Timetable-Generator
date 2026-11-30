package com.school.timetable.service;

import com.school.timetable.entity.TimetableVersion;

public interface TimetableVersionService {

    TimetableVersion createVersion(String name);

    TimetableVersion getActiveVersion();
}

