package com.school.timetable.service.impl;

import com.school.timetable.dto.SubstituteSuggestion;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TimetableEntry;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.service.SubstituteTeacherService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SubstituteTeacherServiceImpl implements SubstituteTeacherService {

    private final TeacherRepository teacherRepository;
    private final TimetableEntryRepository timetableRepository;

    public SubstituteTeacherServiceImpl(
            TeacherRepository teacherRepository,
            TimetableEntryRepository timetableRepository) {

        this.teacherRepository = teacherRepository;
        this.timetableRepository = timetableRepository;
    }

    @Override
    public List<SubstituteSuggestion> suggestTeachers(
            Long schoolId,
            int day,
            int period,
            Long subjectId) {

        List<SubstituteSuggestion> suggestions = new ArrayList<>();

        List<Teacher> teachers = teacherRepository.findBySchoolId(schoolId);

        for (Teacher teacher : teachers) {

            List<TimetableEntry> entries =
                    timetableRepository.findByTeacherId(teacher.getId());

            boolean busy = false;
            int workload = entries.size();

            for (TimetableEntry entry : entries) {

                if (entry.getDayOfWeek() == day &&
                        entry.getPeriodIndex() == period) {

                    busy = true;
                    break;
                }
            }

            if (!busy) {

                int score = 100 - workload;

                suggestions.add(new SubstituteSuggestion(
                        teacher.getId(),
                        teacher.getLastName(),
                        score
                ));
            }
        }

        suggestions.sort((a, b) -> b.getScore() - a.getScore());

        return suggestions;
    }
}