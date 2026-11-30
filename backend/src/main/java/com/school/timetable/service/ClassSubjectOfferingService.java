package com.school.timetable.service;

import com.school.timetable.dto.ClassSubjectOfferingDTO;

import java.util.List;

public interface ClassSubjectOfferingService {

    ClassSubjectOfferingDTO addOffering(ClassSubjectOfferingDTO dto);

    List<ClassSubjectOfferingDTO> getOfferingsByClass(Long classId);

    List<ClassSubjectOfferingDTO> applyGradeTemplate(Long classId);

    void removeOffering(Long id);
}
