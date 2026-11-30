package com.school.timetable.service;

import java.util.List;

import com.school.timetable.dto.SchoolDTO;
import com.school.timetable.entity.School;

public interface SchoolService {

    School createSchool(SchoolDTO dto);

    List<School> getAllSchools();

    School updateSchool(Long id, SchoolDTO dto);

    void deleteSchool(Long id);
}