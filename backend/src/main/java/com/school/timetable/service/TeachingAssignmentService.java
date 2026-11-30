package com.school.timetable.service;

import com.school.timetable.dto.TeachingAssignmentDTO;

import java.util.List;

public interface TeachingAssignmentService {

    TeachingAssignmentDTO createAssignment(TeachingAssignmentDTO dto);

    List<TeachingAssignmentDTO> getAssignmentsBySchool(Long schoolId);

}