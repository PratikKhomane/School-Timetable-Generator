package com.school.timetable.service;

import com.school.timetable.dto.TeacherWorkloadDTO;

import java.util.List;

public interface TeacherWorkloadService {

    List<TeacherWorkloadDTO> getWorkload(Long schoolId);
}