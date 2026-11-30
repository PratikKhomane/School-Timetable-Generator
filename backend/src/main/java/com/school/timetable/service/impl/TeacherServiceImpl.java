package com.school.timetable.service.impl;

import com.school.timetable.dto.TeacherDTO;
import com.school.timetable.entity.ClassTeacherAssignment;
import com.school.timetable.entity.Teacher;
import com.school.timetable.repository.ClassTeacherAssignmentRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final ClassTeacherAssignmentRepository classTeacherAssignmentRepository;

    @Override
    public TeacherDTO createTeacher(TeacherDTO dto) {

        Teacher teacher = Teacher.builder()
                .schoolId(dto.getSchoolId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .education(dto.getEducation())
                .weeklyWorkHours(dto.getWeeklyWorkHours())
                .qualificationLevel(dto.getQualificationLevel())
                .primarySubject(dto.getPrimarySubject())
                .secondarySubject(dto.getSecondarySubject())
                .build();

        Teacher saved = teacherRepository.save(teacher);
        dto.setId(saved.getId());

        syncClassTeacherAssignment(dto, saved.getId());

        return dto;
    }

    @Override
    public List<TeacherDTO> getTeachersBySchool(Long schoolId) {

        return teacherRepository.findBySchoolId(schoolId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public TeacherDTO updateTeacher(Long id, TeacherDTO dto) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow();

        teacher.setFirstName(dto.getFirstName());
        teacher.setLastName(dto.getLastName());
        teacher.setEducation(dto.getEducation());
        teacher.setWeeklyWorkHours(dto.getWeeklyWorkHours());
        teacher.setQualificationLevel(dto.getQualificationLevel());

        teacherRepository.save(teacher);

        dto.setId(teacher.getId());
        dto.setSchoolId(teacher.getSchoolId());
        syncClassTeacherAssignment(dto, teacher.getId());

        return toDto(teacher);
    }

    @Override
    public void deleteTeacher(Long id) {

        classTeacherAssignmentRepository.findByTeacherId(id)
                .forEach(classTeacherAssignmentRepository::delete);
        teacherRepository.deleteById(id);
    }

    private TeacherDTO toDto(Teacher teacher) {
        TeacherDTO dto = new TeacherDTO();
        dto.setId(teacher.getId());
        dto.setSchoolId(teacher.getSchoolId());
        dto.setFirstName(teacher.getFirstName());
        dto.setLastName(teacher.getLastName());
        dto.setEducation(teacher.getEducation());
        dto.setWeeklyWorkHours(teacher.getWeeklyWorkHours());
        dto.setQualificationLevel(teacher.getQualificationLevel());
        dto.setPrimarySubject(teacher.getPrimarySubject());
        dto.setSecondarySubject(teacher.getSecondarySubject());

        classTeacherAssignmentRepository.findByTeacherId(teacher.getId()).stream()
                .findFirst()
                .ifPresent(assignment -> {
                    dto.setClassTeacherOfClassId(assignment.getClassId());
                    dto.setClassTeacherOfSectionId(assignment.getSectionId());
                });

        return dto;
    }

    private void syncClassTeacherAssignment(TeacherDTO dto, Long teacherId) {

        classTeacherAssignmentRepository.findByTeacherId(teacherId)
                .forEach(classTeacherAssignmentRepository::delete);

        if (dto.getClassTeacherOfClassId() == null || dto.getClassTeacherOfSectionId() == null) {
            return;
        }

        classTeacherAssignmentRepository
                .findByClassIdAndSectionId(
                        dto.getClassTeacherOfClassId(),
                        dto.getClassTeacherOfSectionId())
                .ifPresent(classTeacherAssignmentRepository::delete);

        ClassTeacherAssignment assignment = ClassTeacherAssignment.builder()
                .schoolId(dto.getSchoolId())
                .classId(dto.getClassTeacherOfClassId())
                .sectionId(dto.getClassTeacherOfSectionId())
                .teacherId(teacherId)
                .build();

        classTeacherAssignmentRepository.save(assignment);
    }
}
