package com.school.timetable.service;

import com.school.timetable.dto.SectionDTO;

import java.util.List;

public interface SectionService {

    SectionDTO createSection(SectionDTO dto);

    List<SectionDTO> getSectionsByClass(Long classId);

    SectionDTO updateSection(Long id, SectionDTO dto);

    void deleteSection(Long id);
}