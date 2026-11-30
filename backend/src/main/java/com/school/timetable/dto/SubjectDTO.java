package com.school.timetable.dto;

import lombok.Data;

@Data
public class SubjectDTO {

    private Long id;

    private Long schoolId;

    private String name;

    private String type;

    private String category;

    // Number of periods per week for this subject
    private Integer periodsPerWeek;
}