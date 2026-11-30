package com.school.timetable.service;

import com.school.timetable.dto.SubjectDTO;

import java.util.List;

public interface SubjectService {

    SubjectDTO createSubject(SubjectDTO dto);

    List<SubjectDTO> getSubjectsBySchool(Long schoolId);

    SubjectDTO updateSubject(Long id, SubjectDTO dto);

    void deleteSubject(Long id);
}