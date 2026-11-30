package com.school.timetable.service.impl;

import com.school.timetable.dto.ConstraintViolation;
import com.school.timetable.dto.ConflictReport;
import com.school.timetable.entity.ClassEntity;
import com.school.timetable.entity.Section;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.Timetable;
import com.school.timetable.entity.TimetableEntry;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.repository.SectionRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.repository.TimetableRepository;
import com.school.timetable.service.ConflictAnalysisService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConflictAnalysisServiceImpl implements ConflictAnalysisService {

    private final TimetableEntryRepository timetableRepository;
    private final TimetableRepository timetableMetaRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;

    public ConflictAnalysisServiceImpl(
            TimetableEntryRepository timetableRepository,
            TimetableRepository timetableMetaRepository,
            ClassRepository classRepository,
            SectionRepository sectionRepository,
            SubjectRepository subjectRepository) {
        this.timetableRepository = timetableRepository;
        this.timetableMetaRepository = timetableMetaRepository;
        this.classRepository = classRepository;
        this.sectionRepository = sectionRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public List<ConflictReport> analyze(Long timetableId) {

        List<TimetableEntry> entries =
                timetableRepository.findByTimetableId(timetableId);

        List<ConflictReport> reports = new ArrayList<>();

        for (TimetableEntry entry : entries) {

            List<ConstraintViolation> violations = new ArrayList<>();

            for (TimetableEntry other : entries) {

                if (entry == other) continue;

                if (entry.getDayOfWeek() == other.getDayOfWeek()
                        && entry.getPeriodIndex() == other.getPeriodIndex()) {

                    if (entry.getTeacherId().equals(other.getTeacherId())) {

                        violations.add(
                                new ConstraintViolation(
                                        "TeacherConflict",
                                        "Teacher scheduled twice at same time"
                                )
                        );
                    }

                    if (entry.getRoomId() != null
                            && entry.getRoomId().equals(other.getRoomId())) {

                        violations.add(
                                new ConstraintViolation(
                                        "RoomConflict",
                                        "Room used by two classes"
                                )
                        );
                    }

                    if (entry.getClassId().equals(other.getClassId())
                            && entry.getSectionId().equals(other.getSectionId())) {

                        violations.add(
                                new ConstraintViolation(
                                        "ClassConflict",
                                        "Class assigned two subjects simultaneously"
                                )
                        );
                    }
                }
            }

            if (!violations.isEmpty()) {

                reports.add(
                        new ConflictReport(
                                entry.getClassId(),
                                entry.getSectionId(),
                                entry.getSubjectId(),
                                violations
                        )
                );
            }
        }

        enrichNames(timetableId, reports);
        return reports;
    }

    private void enrichNames(Long timetableId, List<ConflictReport> reports) {
        if (reports.isEmpty()) {
            return;
        }
        Long schoolId = timetableMetaRepository.findById(timetableId)
                .map(Timetable::getSchoolId)
                .orElse(null);
        if (schoolId == null) {
            return;
        }

        Map<Long, String> classNames = classRepository.findBySchoolId(schoolId).stream()
                .filter(c -> c.getId() != null)
                .collect(Collectors.toMap(ClassEntity::getId, ClassEntity::getName, (a, b) -> a));
        Map<Long, String> sectionNames = sectionRepository.findAll().stream()
                .filter(s -> s.getId() != null)
                .collect(Collectors.toMap(Section::getId, Section::getName, (a, b) -> a));
        Map<Long, String> subjectNames = subjectRepository.findBySchoolId(schoolId).stream()
                .filter(s -> s.getId() != null)
                .collect(Collectors.toMap(Subject::getId, Subject::getName, (a, b) -> a));

        for (ConflictReport report : reports) {
            report.setClassName(classNames.get(report.getClassId()));
            report.setSectionName(sectionNames.get(report.getSectionId()));
            report.setSubjectName(subjectNames.get(report.getSubjectId()));
        }
    }
}
