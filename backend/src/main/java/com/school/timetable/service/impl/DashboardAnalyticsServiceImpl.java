package com.school.timetable.service.impl;

import com.school.timetable.dto.DashboardAnalyticsDTO;
import com.school.timetable.entity.ClassEntity;
import com.school.timetable.entity.Section;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.Teacher;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.repository.DashboardAnalyticsRepository;
import com.school.timetable.repository.SectionRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardAnalyticsServiceImpl implements DashboardAnalyticsService {

    private final DashboardAnalyticsRepository analyticsRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;

    @Override
    public List<DashboardAnalyticsDTO> getSchoolAnalytics(Long schoolId) {
        List<DashboardAnalyticsDTO> rows = analyticsRepository.getAnalytics(schoolId);
        enrichNames(schoolId, rows);
        return rows;
    }

    private void enrichNames(Long schoolId, List<DashboardAnalyticsDTO> rows) {
        Map<Long, Teacher> teachers = teacherRepository.findBySchoolId(schoolId).stream()
                .filter(t -> t.getId() != null)
                .collect(Collectors.toMap(Teacher::getId, t -> t, (a, b) -> a));
        Map<Long, Subject> subjects = subjectRepository.findBySchoolId(schoolId).stream()
                .filter(s -> s.getId() != null)
                .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
        Map<Long, ClassEntity> classes = classRepository.findBySchoolId(schoolId).stream()
                .filter(c -> c.getId() != null)
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));
        Map<Long, Section> sections = sectionRepository.findAll().stream()
                .filter(s -> s.getId() != null)
                .collect(Collectors.toMap(Section::getId, s -> s, (a, b) -> a));

        for (DashboardAnalyticsDTO row : rows) {
            Teacher teacher = teachers.get(row.getTeacherId());
            if (teacher != null) {
                row.setTeacherName(displayName(teacher.getFirstName(), teacher.getLastName()));
            }
            Subject subject = subjects.get(row.getSubjectId());
            if (subject != null) {
                row.setSubjectName(subject.getName());
            }
            ClassEntity clazz = classes.get(row.getClassId());
            if (clazz != null) {
                row.setClassName(clazz.getName());
            }
            Section section = sections.get(row.getSectionId());
            if (section != null) {
                row.setSectionName(section.getName());
            }
        }
    }

    private static String displayName(String first, String last) {
        String f = first == null ? "" : first.trim();
        String l = last == null ? "" : last.trim();
        return (f + " " + l).trim();
    }
}
