package com.school.timetable.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.school.timetable.dto.SchoolDTO;
import com.school.timetable.entity.School;
import com.school.timetable.repository.SchoolRepository;
import com.school.timetable.service.SchoolService;

@Service
public class SchoolServiceImpl implements SchoolService {

    @Autowired
    private SchoolRepository schoolRepository;

    @Override
    public School createSchool(SchoolDTO dto) {

        School school = new School();
        school.setSchoolName(dto.getSchoolName());
        school.setEmail(dto.getEmail());

        return schoolRepository.save(school);
    }

    @Override
    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    @Override
    public School updateSchool(Long id, SchoolDTO dto) {

        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("School not found: " + id));

        school.setSchoolName(dto.getSchoolName());
        school.setEmail(dto.getEmail());

        return schoolRepository.save(school);
    }

    @Override
    public void deleteSchool(Long id) {
        schoolRepository.deleteById(id);
    }
}
