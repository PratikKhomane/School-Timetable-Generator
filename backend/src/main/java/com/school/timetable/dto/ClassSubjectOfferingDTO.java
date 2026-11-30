package com.school.timetable.dto;

import lombok.Data;

@Data
public class ClassSubjectOfferingDTO {

    private Long id;
    private Long schoolId;
    private Long classId;
    private Long subjectId;
    private Integer periodsPerWeek;
    private String subjectName;
    private String subjectCategory;
}
