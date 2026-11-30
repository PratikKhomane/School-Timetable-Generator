package com.school.timetable.service;

import java.io.ByteArrayInputStream;

public interface TimetableExportService {

    ByteArrayInputStream exportSchoolTimetable(Long schoolId);

    ByteArrayInputStream exportClassTimetable(Long schoolId, Long classId, Long sectionId);

    ByteArrayInputStream exportTeacherTimetable(Long schoolId, Long teacherId);
}
