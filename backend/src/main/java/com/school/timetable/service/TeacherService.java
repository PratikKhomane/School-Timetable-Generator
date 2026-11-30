package com.school.timetable.service;

import com.school.timetable.dto.TeacherDTO;

import java.util.List;

public interface TeacherService {

    TeacherDTO createTeacher(TeacherDTO dto);

    List<TeacherDTO> getTeachersBySchool(Long schoolId);

    TeacherDTO updateTeacher(Long id, TeacherDTO dto);

    void deleteTeacher(Long id);
}