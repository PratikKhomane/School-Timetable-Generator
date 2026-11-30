package com.school.timetable.service;

import com.school.timetable.dto.TeacherUnavailabilityDTO;

import java.util.List;

public interface TeacherUnavailabilityService {

    TeacherUnavailabilityDTO create(TeacherUnavailabilityDTO dto);

    TeacherUnavailabilityDTO update(Long id, TeacherUnavailabilityDTO dto);

    void delete(Long id);

    List<TeacherUnavailabilityDTO> getByTeacher(Long teacherId);
}
