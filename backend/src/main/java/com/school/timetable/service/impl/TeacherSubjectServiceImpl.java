package com.school.timetable.service.impl;

import com.school.timetable.entity.TeacherSubject;
import com.school.timetable.repository.TeacherSubjectRepository;
import com.school.timetable.service.TeacherSubjectService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherSubjectServiceImpl implements TeacherSubjectService {

    private final TeacherSubjectRepository repository;

    public TeacherSubjectServiceImpl(TeacherSubjectRepository repository) {
        this.repository = repository;
    }

    @Override
    public void assignSubject(Long teacherId, Long subjectId) {

        if (repository.existsByTeacherIdAndSubjectId(teacherId, subjectId)) {
            return;
        }

        TeacherSubject mapping = new TeacherSubject(teacherId, subjectId);

        repository.save(mapping);
    }

    @Override
    public List<Long> getSubjectsOfTeacher(Long teacherId) {

        return repository.findByTeacherId(teacherId)
                .stream()
                .map(TeacherSubject::getSubjectId)
                .collect(Collectors.toList());
    }
}