package com.school.timetable.service.impl;

import com.school.timetable.dto.SectionDTO;
import com.school.timetable.entity.Section;
import com.school.timetable.repository.SectionRepository;
import com.school.timetable.service.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

    private final SectionRepository sectionRepository;

    @Override
    public SectionDTO createSection(SectionDTO dto) {

        Section section = Section.builder()
                .classId(dto.getClassId())
                .name(dto.getName())
                .build();

        Section saved = sectionRepository.save(section);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<SectionDTO> getSectionsByClass(Long classId) {

        return sectionRepository.findByClassId(classId)
                .stream()
                .map(s -> {
                    SectionDTO dto = new SectionDTO();
                    dto.setId(s.getId());
                    dto.setClassId(s.getClassId());
                    dto.setName(s.getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public SectionDTO updateSection(Long id, SectionDTO dto) {

        Section section = sectionRepository.findById(id)
                .orElseThrow();

        section.setName(dto.getName());

        sectionRepository.save(section);

        dto.setId(section.getId());
        dto.setClassId(section.getClassId());
        return dto;
    }

    @Override
    public void deleteSection(Long id) {

        sectionRepository.deleteById(id);
    }
}