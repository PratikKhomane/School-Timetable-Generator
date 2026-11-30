package com.school.timetable.service.impl;

import com.school.timetable.dto.TimetableGridCell;
import com.school.timetable.entity.ClassEntity;
import com.school.timetable.entity.Room;
import com.school.timetable.entity.Section;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TimetableEntry;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.repository.RoomRepository;
import com.school.timetable.repository.SectionRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.service.TimetableQueryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableQueryServiceImpl implements TimetableQueryService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final RoomRepository roomRepository;

    @Override
    public Map<Integer, Map<Integer, List<TimetableGridCell>>> getSchoolDayGrid(Long schoolId) {
        return buildMultiCellGrid(timetableEntryRepository.findBySchoolId(schoolId));
    }

    @Override
    public Map<Integer, Map<Integer, TimetableGridCell>> getSchoolGrid(Long schoolId) {
        return buildGrid(timetableEntryRepository.findBySchoolId(schoolId));
    }

    @Override
    public Map<Integer, Map<Integer, TimetableGridCell>> getClassGrid(Long classId, Long sectionId) {
        return buildGrid(timetableEntryRepository.findByClassIdAndSectionId(classId, sectionId));
    }

    @Override
    public Map<Integer, Map<Integer, TimetableGridCell>> getTeacherGrid(Long teacherId) {
        return buildGrid(timetableEntryRepository.findByTeacherId(teacherId));
    }

    @Override
    public Map<Integer, Map<Integer, TimetableGridCell>> getRoomGrid(Long roomId) {
        return buildGrid(timetableEntryRepository.findByRoomId(roomId));
    }

    private Map<Integer, Map<Integer, List<TimetableGridCell>>> buildMultiCellGrid(
            List<TimetableEntry> entries) {

        Map<Integer, Map<Integer, List<TimetableGridCell>>> grid = new HashMap<>();

        if (entries.isEmpty()) {
            return grid;
        }

        LookupMaps lookups = buildLookupMaps(entries);

        for (TimetableEntry entry : entries) {
            TimetableGridCell cell = toGridCell(entry, lookups);
            grid.computeIfAbsent(entry.getDayOfWeek(), k -> new HashMap<>())
                    .computeIfAbsent(entry.getPeriodIndex(), k -> new ArrayList<>())
                    .add(cell);
        }

        for (Map<Integer, List<TimetableGridCell>> dayMap : grid.values()) {
            for (List<TimetableGridCell> cells : dayMap.values()) {
                cells.sort(Comparator
                        .comparingInt((TimetableGridCell c) -> gradeFromName(c.getClassName()))
                        .thenComparing(TimetableGridCell::getSectionName, Comparator.nullsLast(String::compareToIgnoreCase)));
            }
        }

        return grid;
    }

    private static int gradeFromName(String className) {
        if (className == null) {
            return Integer.MAX_VALUE;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(className);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return Integer.MAX_VALUE;
    }

    private Map<Integer, Map<Integer, TimetableGridCell>> buildGrid(List<TimetableEntry> entries) {

        Map<Integer, Map<Integer, TimetableGridCell>> grid = new HashMap<>();

        if (entries.isEmpty()) {
            return grid;
        }

        LookupMaps lookups = buildLookupMaps(entries);

        for (TimetableEntry entry : entries) {
            TimetableGridCell cell = toGridCell(entry, lookups);
            grid.computeIfAbsent(entry.getDayOfWeek(), k -> new HashMap<>())
                    .put(entry.getPeriodIndex(), cell);
        }

        return grid;
    }

    private record LookupMaps(
            Map<Long, Teacher> teachers,
            Map<Long, Subject> subjects,
            Map<Long, ClassEntity> classes,
            Map<Long, Section> sections,
            Map<Long, Room> rooms) {
    }

    private LookupMaps buildLookupMaps(List<TimetableEntry> entries) {

        Set<Long> teacherIds = new HashSet<>();
        Set<Long> subjectIds = new HashSet<>();
        Set<Long> classIds = new HashSet<>();
        Set<Long> sectionIds = new HashSet<>();
        Set<Long> roomIds = new HashSet<>();

        for (TimetableEntry entry : entries) {
            if (entry.getTeacherId() != null) {
                teacherIds.add(entry.getTeacherId());
            }
            if (entry.getSubjectId() != null) {
                subjectIds.add(entry.getSubjectId());
            }
            if (entry.getClassId() != null) {
                classIds.add(entry.getClassId());
            }
            if (entry.getSectionId() != null) {
                sectionIds.add(entry.getSectionId());
            }
            if (entry.getRoomId() != null) {
                roomIds.add(entry.getRoomId());
            }
        }

        return new LookupMaps(
                toMap(teacherIds, teacherRepository, Teacher::getId),
                toMap(subjectIds, subjectRepository, Subject::getId),
                toMap(classIds, classRepository, ClassEntity::getId),
                toMap(sectionIds, sectionRepository, Section::getId),
                toMap(roomIds, roomRepository, Room::getId));
    }

    private TimetableGridCell toGridCell(TimetableEntry entry, LookupMaps lookups) {
        Teacher teacher = lookup(lookups.teachers(), entry.getTeacherId());
        Subject subject = lookup(lookups.subjects(), entry.getSubjectId());
        ClassEntity schoolClass = lookup(lookups.classes(), entry.getClassId());
        Section section = lookup(lookups.sections(), entry.getSectionId());
        Room room = lookup(lookups.rooms(), entry.getRoomId());

        return new TimetableGridCell(
                entry.getClassId(),
                schoolClass != null ? schoolClass.getName() : null,
                entry.getSectionId(),
                section != null ? section.getName() : null,
                entry.getSubjectId(),
                subject != null ? subject.getName() : null,
                entry.getTeacherId(),
                formatTeacherName(teacher),
                entry.getRoomId(),
                room != null ? room.getName() : null);
    }

    private static <T> Map<Long, T> toMap(
            Set<Long> ids,
            org.springframework.data.repository.ListCrudRepository<T, Long> repository,
            Function<T, Long> idGetter) {

        if (ids.isEmpty()) {
            return Map.of();
        }

        return repository.findAllById(ids).stream()
                .collect(Collectors.toMap(idGetter, Function.identity(), (left, right) -> left));
    }

    private static <T> T lookup(Map<Long, T> map, Long id) {
        return id == null ? null : map.get(id);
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
}
