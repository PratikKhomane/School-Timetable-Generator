package com.school.timetable.service.impl;

import com.school.timetable.dto.SubjectDTO;
import com.school.timetable.entity.Subject;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;

    @Override
    public SubjectDTO createSubject(SubjectDTO dto) {

        Subject subject = Subject.builder()
                .schoolId(dto.getSchoolId())
                .name(dto.getName())
                .type(dto.getType())
                .category(dto.getCategory())
                .periodsPerWeek(dto.getPeriodsPerWeek())
                .build();

        Subject saved = subjectRepository.save(subject);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<SubjectDTO> getSubjectsBySchool(Long schoolId) {

        return subjectRepository.findBySchoolId(schoolId)
                .stream()
                .map(s -> {
                    SubjectDTO dto = new SubjectDTO();
                    dto.setId(s.getId());
                    dto.setSchoolId(s.getSchoolId());
                    dto.setName(s.getName());
                    dto.setType(s.getType());
                    dto.setCategory(s.getCategory());
                    dto.setPeriodsPerWeek(s.getPeriodsPerWeek());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public SubjectDTO updateSubject(Long id, SubjectDTO dto) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow();

        subject.setName(dto.getName());
        subject.setType(dto.getType());
        subject.setCategory(dto.getCategory());
        subject.setPeriodsPerWeek(dto.getPeriodsPerWeek());

        subjectRepository.save(subject);

        dto.setId(subject.getId());
        dto.setSchoolId(subject.getSchoolId());
        return dto;
    }

    @Override
    public void deleteSubject(Long id) {

        subjectRepository.deleteById(id);
    }
}