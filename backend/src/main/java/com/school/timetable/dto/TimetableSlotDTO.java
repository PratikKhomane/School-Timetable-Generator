package com.school.timetable.dto;

import lombok.Data;

@Data
public class TimetableSlotDTO {

    private Long id;

    private Long timetableId;

    private Long dayId;

    private Long periodId;

    private Long subjectId;

    private Long teacherId;

    private Long roomId;
}