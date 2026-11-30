package com.school.timetable.dto;

import lombok.Data;

@Data
public class TeachingAssignmentDTO {

    private Long id;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private Long subjectId;

    private Long teacherId;

    private Integer periodsPerWeek;

    private Boolean labRequired;

    private String className;

    private String sectionName;

    private String subjectName;

    private String teacherName;
}