package com.school.timetable.dto;

import lombok.Data;

@Data
public class RoomDTO {

    private Long id;

    private Long schoolId;

    private String name;

    private Integer capacity;

    private String type;
}