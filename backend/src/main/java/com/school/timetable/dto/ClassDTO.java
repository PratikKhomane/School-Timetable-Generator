package com.school.timetable.dto;

import lombok.Data;

@Data
public class ClassDTO {

    private Long id;
    private Long schoolId;
    private String name;
    private Integer gradeLevel;
}