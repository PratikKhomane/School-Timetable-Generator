package com.school.timetable.service;

import java.util.List;

public interface TeacherSubjectService {

    void assignSubject(Long teacherId, Long subjectId);

    List<Long> getSubjectsOfTeacher(Long teacherId);

}