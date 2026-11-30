package com.school.timetable.service.impl;

import com.school.timetable.entity.ClassEntity;
import com.school.timetable.entity.Day;
import com.school.timetable.entity.Period;
import com.school.timetable.entity.School;
import com.school.timetable.entity.Section;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.Teacher;
import com.school.timetable.entity.TimetableEntry;
import com.school.timetable.repository.ClassRepository;
import com.school.timetable.repository.DayRepository;
import com.school.timetable.repository.PeriodRepository;
import com.school.timetable.repository.SchoolRepository;
import com.school.timetable.repository.SectionRepository;
import com.school.timetable.repository.SubjectRepository;
import com.school.timetable.repository.TeacherRepository;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.service.TimetableExportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableExportServiceImpl implements TimetableExportService {

    private static final Pattern LEADING_NUMBER = Pattern.compile("(\\d+)");

    private final TimetableEntryRepository timetableEntryRepository;
    private final DayRepository dayRepository;
    private final PeriodRepository periodRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;
    private final SchoolRepository schoolRepository;

    @Override
    public ByteArrayInputStream exportSchoolTimetable(Long schoolId) {
        List<TimetableEntry> entries = timetableEntryRepository.findBySchoolId(schoolId);
        ExportContext context = buildContext(schoolId, entries);
        String schoolName = schoolRepository.findById(schoolId)
                .map(School::getSchoolName)
                .orElse("School");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            writeTeacherWiseSchoolSheet(workbook, "General Timetable", schoolName, schoolId, entries, context);
            return toStream(workbook);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export school timetable", e);
        }
    }

    @Override
    public ByteArrayInputStream exportClassTimetable(Long schoolId, Long classId, Long sectionId) {
        List<TimetableEntry> entries =
                timetableEntryRepository.findByClassIdAndSectionId(classId, sectionId);
        ExportContext context = buildContext(schoolId, entries);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            String sheetName = safeSheetName(classLabel(context, classId)
                    + " - " + sectionLabel(context, sectionId));
            writeGridSheet(workbook, sheetName, entries, context, true);
            return toStream(workbook);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export class timetable", e);
        }
    }

    @Override
    public ByteArrayInputStream exportTeacherTimetable(Long schoolId, Long teacherId) {
        List<TimetableEntry> entries = timetableEntryRepository.findByTeacherId(teacherId);
        ExportContext context = buildContext(schoolId, entries);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            String sheetName = safeSheetName(teacherLabel(context, teacherId));
            writeGridSheet(workbook, sheetName, entries, context, false);
            return toStream(workbook);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export teacher timetable", e);
        }
    }

    /**
     * Teacher-wise general timetable matching school master format:
     * rows = teachers, columns = Day groups each with periods 1..N,
     * each cell = subject + class code (e.g. Math / 10B).
     */
    private void writeTeacherWiseSchoolSheet(
            XSSFWorkbook workbook,
            String sheetName,
            String schoolName,
            Long schoolId,
            List<TimetableEntry> entries,
            ExportContext context) {

        var sheet = workbook.createSheet(sheetName);
        List<Integer> dayIndices = context.dayIndices(entries);
        List<Integer> periodIndices = context.periodIndices(entries).stream()
                .filter(p -> !context.isBreakPeriod(p))
                .toList();
        if (periodIndices.isEmpty()) {
            periodIndices = context.periodIndices(entries);
        }

        List<Teacher> teachers = teacherRepository.findBySchoolId(schoolId).stream()
                .sorted(Comparator.comparing(
                        (Teacher t) -> displayName(t.getFirstName(), t.getLastName()),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();

        Set<Long> scheduledTeacherIds = entries.stream()
                .map(TimetableEntry::getTeacherId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!scheduledTeacherIds.isEmpty()) {
            List<Teacher> fromEntries = teachers.stream()
                    .filter(t -> scheduledTeacherIds.contains(t.getId()))
                    .toList();
            if (!fromEntries.isEmpty()) {
                teachers = fromEntries;
            }
        }

        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 10);

        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        CellStyle headerStyle = borderStyle(workbook);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapText(true);

        CellStyle cellStyle = borderStyle(workbook);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setWrapText(true);

        CellStyle labelStyle = borderStyle(workbook);
        labelStyle.setFont(headerFont);
        labelStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        int totalPeriodCols = dayIndices.size() * periodIndices.size();
        int lastCol = 1 + totalPeriodCols; // 0=Sr, 1=Teacher, then periods

        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(schoolName);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, Math.max(lastCol, 1)));
        titleRow.setHeightInPoints(22);

        Row subtitleRow = sheet.createRow(1);
        Cell subtitleCell = subtitleRow.createCell(0);
        subtitleCell.setCellValue("General Timetable");
        subtitleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, Math.max(lastCol, 1)));
        subtitleRow.setHeightInPoints(20);

        Row dayRow = sheet.createRow(2);
        Row periodRow = sheet.createRow(3);

        Cell srHeader = dayRow.createCell(0);
        srHeader.setCellValue("Sr");
        srHeader.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(2, 3, 0, 0));

        Cell teacherHeader = dayRow.createCell(1);
        teacherHeader.setCellValue("Teacher Name");
        teacherHeader.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(2, 3, 1, 1));

        periodRow.createCell(0).setCellStyle(headerStyle);
        periodRow.createCell(1).setCellStyle(headerStyle);

        int col = 2;
        for (Integer day : dayIndices) {
            int startCol = col;
            Cell dayCell = dayRow.createCell(col);
            dayCell.setCellValue(context.dayLabel(day));
            dayCell.setCellStyle(headerStyle);

            for (int p = 0; p < periodIndices.size(); p++) {
                if (col != startCol) {
                    dayRow.createCell(col).setCellStyle(headerStyle);
                }
                Cell periodCell = periodRow.createCell(col);
                periodCell.setCellValue(String.valueOf(p + 1));
                periodCell.setCellStyle(headerStyle);
                col++;
            }
            int endCol = col - 1;
            if (endCol > startCol) {
                sheet.addMergedRegion(new CellRangeAddress(2, 2, startCol, endCol));
            }
        }

        Map<String, TimetableEntry> cellMap = new HashMap<>();
        for (TimetableEntry entry : entries) {
            if (entry.getTeacherId() == null) {
                continue;
            }
            String key = entry.getTeacherId() + ":" + entry.getDayOfWeek() + ":" + entry.getPeriodIndex();
            cellMap.putIfAbsent(key, entry);
        }

        int rowIndex = 4;
        int serial = 1;
        for (Teacher teacher : teachers) {
            Row row = sheet.createRow(rowIndex++);
            Cell srCell = row.createCell(0);
            srCell.setCellValue(serial++);
            srCell.setCellStyle(labelStyle);

            Cell nameCell = row.createCell(1);
            nameCell.setCellValue(displayName(teacher.getFirstName(), teacher.getLastName()));
            nameCell.setCellStyle(labelStyle);

            col = 2;
            for (Integer day : dayIndices) {
                for (Integer period : periodIndices) {
                    Cell cell = row.createCell(col++);
                    cell.setCellStyle(cellStyle);
                    TimetableEntry entry = cellMap.get(teacher.getId() + ":" + day + ":" + period);
                    if (entry == null) {
                        cell.setCellValue("");
                        continue;
                    }
                    cell.setCellValue(
                            subjectLabel(context, entry.getSubjectId())
                                    + "\n"
                                    + classSectionCode(context, entry.getClassId(), entry.getSectionId()));
                }
            }
            row.setHeightInPoints(32);
        }

        sheet.setColumnWidth(0, 1200);
        sheet.setColumnWidth(1, 5500);
        for (int i = 2; i <= lastCol; i++) {
            sheet.setColumnWidth(i, 2800);
        }
        sheet.createFreezePane(2, 4);
    }

    private void writeGridSheet(
            XSSFWorkbook workbook,
            String sheetName,
            List<TimetableEntry> entries,
            ExportContext context,
            boolean classView) {

        var sheet = workbook.createSheet(sheetName);
        List<Integer> dayIndices = context.dayIndices(entries);
        List<Integer> periodIndices = context.periodIndices(entries);

        CellStyle wrapStyle = workbook.createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setVerticalAlignment(VerticalAlignment.TOP);

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Day");
        for (int i = 0; i < periodIndices.size(); i++) {
            header.createCell(i + 1).setCellValue(context.periodLabel(periodIndices.get(i)));
        }

        Map<String, TimetableEntry> cellMap = new HashMap<>();
        for (TimetableEntry entry : entries) {
            cellMap.put(entry.getDayOfWeek() + ":" + entry.getPeriodIndex(), entry);
        }

        int rowIndex = 1;
        for (Integer day : dayIndices) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(context.dayLabel(day));

            for (int p = 0; p < periodIndices.size(); p++) {
                Integer period = periodIndices.get(p);
                TimetableEntry entry = cellMap.get(day + ":" + period);
                Cell cell = row.createCell(p + 1);
                cell.setCellStyle(wrapStyle);

                if (entry == null) {
                    if (context.isBreakPeriod(period)) {
                        cell.setCellValue("Break");
                    } else {
                        cell.setCellValue("—");
                    }
                    continue;
                }

                String cellText = classView
                        ? subjectLabel(context, entry.getSubjectId()) + "\n"
                                + teacherLabel(context, entry.getTeacherId())
                        : subjectLabel(context, entry.getSubjectId()) + "\n"
                                + classSectionCode(context, entry.getClassId(), entry.getSectionId());
                cell.setCellValue(cellText);
            }
            row.setHeightInPoints(45);
        }

        sheet.setColumnWidth(0, 4000);
        for (int i = 1; i <= periodIndices.size(); i++) {
            sheet.setColumnWidth(i, 6000);
        }
        sheet.createFreezePane(1, 1);
    }

    private ExportContext buildContext(Long schoolId, List<TimetableEntry> entries) {
        List<Day> days = dayRepository.findBySchoolIdOrderByOrderIndex(schoolId).stream()
                .filter(d -> !Boolean.FALSE.equals(d.getWorkingDay()))
                .sorted(Comparator.comparingInt(d -> d.getOrderIndex() == null ? 0 : d.getOrderIndex() - 1))
                .toList();

        List<Period> periods = periodRepository.findBySchoolIdOrderByOrderIndex(schoolId);

        Set<Long> teacherIds = entries.stream()
                .map(TimetableEntry::getTeacherId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> subjectIds = entries.stream()
                .map(TimetableEntry::getSubjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> classIds = entries.stream()
                .map(TimetableEntry::getClassId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> sectionIds = entries.stream()
                .map(TimetableEntry::getSectionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Include all school teachers so free slots stay blank in master sheet.
        Map<Long, Teacher> teachers = teacherRepository.findBySchoolId(schoolId).stream()
                .filter(t -> t.getId() != null)
                .collect(Collectors.toMap(Teacher::getId, t -> t, (a, b) -> a));
        for (Long id : teacherIds) {
            teachers.computeIfAbsent(id, missing -> teacherRepository.findById(missing).orElse(null));
        }
        teachers.values().removeIf(Objects::isNull);

        Map<Long, Subject> subjects = subjectRepository.findAllById(subjectIds).stream()
                .collect(Collectors.toMap(Subject::getId, s -> s));
        Map<Long, ClassEntity> classes = classRepository.findAllById(classIds).stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c));
        Map<Long, Section> sections = sectionRepository.findAllById(sectionIds).stream()
                .collect(Collectors.toMap(Section::getId, s -> s));

        return new ExportContext(schoolId, days, periods, teachers, subjects, classes, sections);
    }

    private static CellStyle borderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private String classSectionCode(ExportContext context, Long classId, Long sectionId) {
        String className = classLabel(context, classId);
        String sectionName = sectionLabel(context, sectionId);
        if (sectionName == null || sectionName.isBlank() || sectionName.startsWith("Section ")) {
            return className.replace(" ", "");
        }
        String compactClass = className.replace(" ", "");
        String compactSection = sectionName.replace(" ", "");
        if (compactClass.toUpperCase().endsWith(compactSection.toUpperCase())) {
            return compactClass;
        }
        return compactClass + compactSection;
    }

    private String classLabel(ExportContext context, Long classId) {
        ClassEntity entity = context.classes().get(classId);
        return entity != null && entity.getName() != null ? entity.getName() : "Class " + classId;
    }

    private String sectionLabel(ExportContext context, Long sectionId) {
        Section entity = context.sections().get(sectionId);
        return entity != null && entity.getName() != null ? entity.getName() : "Section " + sectionId;
    }

    private String teacherLabel(ExportContext context, Long teacherId) {
        Teacher entity = context.teachers().get(teacherId);
        if (entity == null) {
            return "Teacher " + teacherId;
        }
        return displayName(entity.getFirstName(), entity.getLastName());
    }

    private String subjectLabel(ExportContext context, Long subjectId) {
        Subject entity = context.subjects().get(subjectId);
        return entity != null && entity.getName() != null ? entity.getName() : "Subject " + subjectId;
    }

    private static String displayName(String first, String last) {
        String f = first == null ? "" : first.trim();
        String l = last == null ? "" : last.trim();
        String full = (f + " " + l).trim();
        return full.isEmpty() ? "Teacher" : full;
    }

    static int gradeSortKey(ClassEntity entity) {
        if (entity != null && entity.getGradeLevel() != null) {
            return entity.getGradeLevel();
        }
        if (entity != null && entity.getName() != null) {
            Matcher m = LEADING_NUMBER.matcher(entity.getName());
            if (m.find()) {
                return Integer.parseInt(m.group(1));
            }
        }
        return Integer.MAX_VALUE;
    }

    static int gradeSortKeyFromName(String className) {
        if (className == null) {
            return Integer.MAX_VALUE;
        }
        Matcher m = LEADING_NUMBER.matcher(className);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return Integer.MAX_VALUE;
    }

    private String safeSheetName(String name) {
        String trimmed = name.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        return trimmed.length() > 31 ? trimmed.substring(0, 31) : trimmed;
    }

    private ByteArrayInputStream toStream(XSSFWorkbook workbook) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        return new ByteArrayInputStream(out.toByteArray());
    }

    private record ExportContext(
            Long schoolId,
            List<Day> days,
            List<Period> periods,
            Map<Long, Teacher> teachers,
            Map<Long, Subject> subjects,
            Map<Long, ClassEntity> classes,
            Map<Long, Section> sections) {

        List<Integer> dayIndices(List<TimetableEntry> entries) {
            if (!days.isEmpty()) {
                List<Integer> indices = new ArrayList<>();
                for (int i = 0; i < days.size(); i++) {
                    indices.add(i);
                }
                return indices;
            }
            return entries.stream()
                    .map(TimetableEntry::getDayOfWeek)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .toList();
        }

        List<Integer> periodIndices(List<TimetableEntry> entries) {
            if (!periods.isEmpty()) {
                List<Integer> indices = new ArrayList<>();
                for (int i = 0; i < periods.size(); i++) {
                    indices.add(i);
                }
                int maxFromEntries = entries.stream()
                        .map(TimetableEntry::getPeriodIndex)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(-1);
                for (int i = indices.size(); i <= maxFromEntries; i++) {
                    indices.add(i);
                }
                return indices;
            }
            return entries.stream()
                    .map(TimetableEntry::getPeriodIndex)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .toList();
        }

        String dayLabel(int dayIndex) {
            if (dayIndex >= 0 && dayIndex < days.size()) {
                Day day = days.get(dayIndex);
                return day.getName() != null ? day.getName() : "Day " + (dayIndex + 1);
            }
            return "Day " + (dayIndex + 1);
        }

        String periodLabel(int periodIndex) {
            if (periodIndex >= 0 && periodIndex < periods.size()) {
                Period period = periods.get(periodIndex);
                return period.getName() != null ? period.getName() : "P" + (periodIndex + 1);
            }
            return "P" + (periodIndex + 1);
        }

        boolean isBreakPeriod(int periodIndex) {
            if (periodIndex >= 0 && periodIndex < periods.size()) {
                return Boolean.TRUE.equals(periods.get(periodIndex).getBreakPeriod());
            }
            return false;
        }
    }
}
