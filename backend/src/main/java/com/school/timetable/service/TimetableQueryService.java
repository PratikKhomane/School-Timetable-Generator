package com.school.timetable.service;

import com.school.timetable.dto.TimetableGridCell;

import java.util.List;
import java.util.Map;

public interface TimetableQueryService {

    Map<Integer, Map<Integer, List<TimetableGridCell>>> getSchoolDayGrid(Long schoolId);

    Map<Integer, Map<Integer, TimetableGridCell>> getSchoolGrid(Long schoolId);

    Map<Integer, Map<Integer, TimetableGridCell>> getClassGrid(Long classId, Long sectionId);

    Map<Integer, Map<Integer, TimetableGridCell>> getTeacherGrid(Long teacherId);

    Map<Integer, Map<Integer, TimetableGridCell>> getRoomGrid(Long roomId);
    

}