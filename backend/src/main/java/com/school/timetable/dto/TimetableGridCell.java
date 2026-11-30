package com.school.timetable.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TimetableGridCell {

    private Long classId;
    private String className;

    private Long sectionId;
    private String sectionName;

    private Long subjectId;
    private String subjectName;

    private Long teacherId;
    private String teacherName;

    private Long roomId;
    private String roomName;
}