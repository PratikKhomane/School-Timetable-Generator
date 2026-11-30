package com.school.timetable.dto;

import lombok.Data;

@Data
public class TimetableDTO {

    private Long id;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private String academicYear;

    private Boolean generated;
}