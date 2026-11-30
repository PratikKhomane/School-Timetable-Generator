package com.school.timetable.dto;

import lombok.Data;

@Data
public class TeacherUnavailabilityDTO {

    private Long id;

    private Long schoolId;

    private Long teacherId;

    private Long dayId;

    private Long periodId;
}