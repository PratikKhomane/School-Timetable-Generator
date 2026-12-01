package com.school.timetable.service.impl;

import com.school.timetable.dto.TeachingAssignmentDTO;
import com.school.timetable.entity.*;
import com.school.timetable.repository.*;
import com.school.timetable.service.TeachingAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeachingAssignmentServiceImpl implements TeachingAssignmentService {

    private final TeachingAssignmentRepository repository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    @Override
    public TeachingAssignmentDTO createAssignment(TeachingAssignmentDTO dto) {

        TeachingAssignment assignment = TeachingAssignment.builder()
                .schoolId(dto.getSchoolId())
                .classId(dto.getClassId())
                .sectionId(dto.getSectionId())
                .subjectId(dto.getSubjectId())
                .teacherId(dto.getTeacherId())
                .periodsPerWeek(dto.getPeriodsPerWeek())
                .labRequired(dto.getLabRequired())
                .build();

        TeachingAssignment saved = repository.save(assignment);

        return toDto(saved, loadReferenceMaps(List.of(saved)));
    }

    @Override
    public TeachingAssignmentDTO updateAssignment(Long id, TeachingAssignmentDTO dto) {
        TeachingAssignment existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found with id: " + id));

        if (dto.getSchoolId() != null) {
            existing.setSchoolId(dto.getSchoolId());
        }
        existing.setClassId(dto.getClassId());
        existing.setSectionId(dto.getSectionId());
        existing.setSubjectId(dto.getSubjectId());
        existing.setTeacherId(dto.getTeacherId());
        existing.setPeriodsPerWeek(dto.getPeriodsPerWeek());
        existing.setLabRequired(dto.getLabRequired());

        TeachingAssignment updated = repository.save(existing);

        return toDto(updated, loadReferenceMaps(List.of(updated)));
    }

    @Override
    public void deleteAssignment(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assignment not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<TeachingAssignmentDTO> getAssignmentsBySchool(Long schoolId) {

        List<TeachingAssignment> assignments = repository.findBySchoolId(schoolId);
        ReferenceMaps references = loadReferenceMaps(assignments);

        return assignments.stream()
                .map(assignment -> toDto(assignment, references))
                .collect(Collectors.toList());
    }

    private ReferenceMaps loadReferenceMaps(List<TeachingAssignment> assignments) {

        Set<Long> classIds = assignments.stream()
                .map(TeachingAssignment::getClassId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> sectionIds = assignments.stream()
                .map(TeachingAssignment::getSectionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> subjectIds = assignments.stream()
                .map(TeachingAssignment::getSubjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> teacherIds = assignments.stream()
                .map(TeachingAssignment::getTeacherId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, ClassEntity> classes = classIds.isEmpty()
                ? Map.of()
                : classRepository.findAllById(classIds).stream()
                .collect(Collectors.toMap(ClassEntity::getId, Function.identity()));
        Map<Long, Section> sections = sectionIds.isEmpty()
                ? Map.of()
                : sectionRepository.findAllById(sectionIds).stream()
                .collect(Collectors.toMap(Section::getId, Function.identity()));
        Map<Long, Subject> subjects = subjectIds.isEmpty()
                ? Map.of()
                : subjectRepository.findAllById(subjectIds).stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
        Map<Long, Teacher> teachers = teacherIds.isEmpty()
                ? Map.of()
                : teacherRepository.findAllById(teacherIds).stream()
                .collect(Collectors.toMap(Teacher::getId, Function.identity()));

        return new ReferenceMaps(classes, sections, subjects, teachers);
    }

    private TeachingAssignmentDTO toDto(TeachingAssignment assignment, ReferenceMaps references) {

        TeachingAssignmentDTO dto = new TeachingAssignmentDTO();
        dto.setId(assignment.getId());
        dto.setSchoolId(assignment.getSchoolId());
        dto.setClassId(assignment.getClassId());
        dto.setSectionId(assignment.getSectionId());
        dto.setSubjectId(assignment.getSubjectId());
        dto.setTeacherId(assignment.getTeacherId());
        dto.setPeriodsPerWeek(assignment.getPeriodsPerWeek());
        dto.setLabRequired(assignment.getLabRequired());

        ClassEntity schoolClass = references.classes().get(assignment.getClassId());
        Section section = references.sections().get(assignment.getSectionId());
        Subject subject = references.subjects().get(assignment.getSubjectId());
        Teacher teacher = references.teachers().get(assignment.getTeacherId());

        dto.setClassName(schoolClass != null ? schoolClass.getName() : null);
        dto.setSectionName(section != null ? section.getName() : null);
        dto.setSubjectName(subject != null ? subject.getName() : null);
        dto.setTeacherName(formatTeacherName(teacher));

        return dto;
    }

    private static String formatTeacherName(Teacher teacher) {
        if (teacher == null) {
            return null;
        }

        String first = teacher.getFirstName() != null ? teacher.getFirstName().trim() : "";
        String last = teacher.getLastName() != null ? teacher.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();
        return fullName.isEmpty() ? null : fullName;
    }

    private record ReferenceMaps(
            Map<Long, ClassEntity> classes,
            Map<Long, Section> sections,
            Map<Long, Subject> subjects,
            Map<Long, Teacher> teachers) {
    }
}
