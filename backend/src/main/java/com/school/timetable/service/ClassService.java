package com.school.timetable.service;

import com.school.timetable.dto.ClassDTO;

import java.util.List;

public interface ClassService {

    ClassDTO createClass(ClassDTO dto);

    List<ClassDTO> getClassesBySchool(Long schoolId);

    ClassDTO updateClass(Long id, ClassDTO dto);

    void deleteClass(Long id);
}