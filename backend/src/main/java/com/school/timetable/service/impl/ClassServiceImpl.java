package com.school.timetable.service.impl;

import com.school.timetable.dto.ClassDTO;
import com.school.timetable.entity.ClassEntity;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.service.ClassService;
import com.school.timetable.service.GradeSubjectPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassRepository classRepository;

    @Override
    public ClassDTO createClass(ClassDTO dto) {

        ClassEntity entity = ClassEntity.builder()
                .name(dto.getName())
                .schoolId(dto.getSchoolId())
                .gradeLevel(resolveGradeLevel(dto))
                .build();

        ClassEntity saved = classRepository.save(entity);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<ClassDTO> getClassesBySchool(Long schoolId) {

        return classRepository.findBySchoolId(schoolId)
                .stream()
                .map(c -> {
                    ClassDTO dto = new ClassDTO();
                    dto.setId(c.getId());
                    dto.setName(c.getName());
                    dto.setSchoolId(c.getSchoolId());
                    dto.setGradeLevel(c.getGradeLevel());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ClassDTO updateClass(Long id, ClassDTO dto) {

        ClassEntity entity = classRepository.findById(id)
                .orElseThrow();

        entity.setName(dto.getName());
        entity.setGradeLevel(resolveGradeLevel(dto));

        classRepository.save(entity);

        dto.setId(entity.getId());
        dto.setSchoolId(entity.getSchoolId());
        return dto;
    }

    @Override
    public void deleteClass(Long id) {

        classRepository.deleteById(id);
    }

    private Integer resolveGradeLevel(ClassDTO dto) {
        if (dto.getGradeLevel() != null) {
            return dto.getGradeLevel();
        }
        return GradeSubjectPolicy.parseGradeFromClassName(dto.getName());
    }
}