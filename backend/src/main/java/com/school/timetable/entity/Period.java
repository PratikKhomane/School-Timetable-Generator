package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "periods")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Period {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private String name;

    private String startTime;

    private String endTime;

    private Integer orderIndex;

    private Boolean breakPeriod;
}