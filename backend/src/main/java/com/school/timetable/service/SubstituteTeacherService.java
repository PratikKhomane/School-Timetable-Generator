package com.school.timetable.service;

import com.school.timetable.dto.SubstituteSuggestion;

import java.util.List;

public interface SubstituteTeacherService {

    List<SubstituteSuggestion> suggestTeachers(
            Long schoolId,
            int day,
            int period,
            Long subjectId
    );
}