package com.school.timetable.dto;

import lombok.Data;

@Data
public class PeriodDTO {

    private Long id;

    private Long schoolId;

    private String name;

    private String startTime;

    private String endTime;

    private Integer orderIndex;

    private Boolean breakPeriod;
}