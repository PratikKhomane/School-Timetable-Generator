package com.school.timetable.dto;

import lombok.Data;

@Data
public class DayDTO {

    private Long id;

    private Long schoolId;

    private String name;

    private Integer orderIndex;

    private Boolean workingDay;

    private Integer periodsPerDay;
}