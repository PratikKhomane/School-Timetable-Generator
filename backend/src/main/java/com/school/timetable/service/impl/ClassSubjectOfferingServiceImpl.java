package com.school.timetable.service.impl;

import com.school.timetable.dto.ClassSubjectOfferingDTO;
import com.school.timetable.entity.ClassEntity;
import com.school.timetable.entity.ClassSubjectOffering;
import com.school.timetable.entity.Subject;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.repository.ClassSubjectOfferingRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.service.ClassSubjectOfferingService;
import com.school.timetable.service.GradeSubjectPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassSubjectOfferingServiceImpl implements ClassSubjectOfferingService {

    private final ClassSubjectOfferingRepository offeringRepository;
    private final ClassRepository classRepository;
    private final SubjectRepository subjectRepository;

    @Override
    public ClassSubjectOfferingDTO addOffering(ClassSubjectOfferingDTO dto) {

        if (offeringRepository.existsByClassIdAndSubjectId(dto.getClassId(), dto.getSubjectId())) {
            throw new IllegalArgumentException("Subject already offered for this class");
        }

        ClassSubjectOffering offering = ClassSubjectOffering.builder()
                .schoolId(dto.getSchoolId())
                .classId(dto.getClassId())
                .subjectId(dto.getSubjectId())
                .periodsPerWeek(dto.getPeriodsPerWeek())
                .build();

        ClassSubjectOffering saved = offeringRepository.save(offering);
        return toDto(saved);
    }

    @Override
    public List<ClassSubjectOfferingDTO> getOfferingsByClass(Long classId) {

        return offeringRepository.findByClassId(classId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public List<ClassSubjectOfferingDTO> applyGradeTemplate(Long classId) {

        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));

        Integer gradeLevel = classEntity.getGradeLevel();
        if (gradeLevel == null) {
            gradeLevel = GradeSubjectPolicy.parseGradeFromClassName(classEntity.getName());
        }
        if (gradeLevel == null) {
            throw new IllegalArgumentException(
                    "Set gradeLevel on the class or use a name like 'Class 9' before applying template");
        }

        List<Subject> schoolSubjects = subjectRepository.findBySchoolId(classEntity.getSchoolId());
        List<Subject> matched = GradeSubjectPolicy.filterSubjectsForGrade(gradeLevel, schoolSubjects);

        if (matched.isEmpty()) {
            throw new IllegalArgumentException(
                    "No subjects match grade " + gradeLevel + ". Add subjects with appropriate categories first.");
        }

        List<ClassSubjectOfferingDTO> created = new ArrayList<>();

        for (Subject subject : matched) {
            if (offeringRepository.existsByClassIdAndSubjectId(classId, subject.getId())) {
                continue;
            }

            ClassSubjectOffering offering = ClassSubjectOffering.builder()
                    .schoolId(classEntity.getSchoolId())
                    .classId(classId)
                    .subjectId(subject.getId())
                    .periodsPerWeek(subject.getPeriodsPerWeek())
                    .build();

            created.add(toDto(offeringRepository.save(offering)));
        }

        return created;
    }

    @Override
    public void removeOffering(Long id) {
        offeringRepository.deleteById(id);
    }

    private ClassSubjectOfferingDTO toDto(ClassSubjectOffering offering) {

        ClassSubjectOfferingDTO dto = new ClassSubjectOfferingDTO();
        dto.setId(offering.getId());
        dto.setSchoolId(offering.getSchoolId());
        dto.setClassId(offering.getClassId());
        dto.setSubjectId(offering.getSubjectId());
        dto.setPeriodsPerWeek(offering.getPeriodsPerWeek());

        subjectRepository.findById(offering.getSubjectId()).ifPresent(subject -> {
            dto.setSubjectName(subject.getName());
            dto.setSubjectCategory(subject.getCategory());
        });

        return dto;
    }
}
