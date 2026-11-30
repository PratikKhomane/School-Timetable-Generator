package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "days")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Day {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private String name;

    private Integer orderIndex;

    private Boolean workingDay;

    /**
     * Number of teaching periods on this day. When null, school default is used.
     */
    private Integer periodsPerDay;
}