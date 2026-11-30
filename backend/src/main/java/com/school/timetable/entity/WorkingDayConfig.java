package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(name = "working_day_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkingDayConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    /**
     * Index of the day in the week, 0-based
     * (e.g. 0 = Monday, 5 = Saturday).
     */
    private Integer dayOfWeek;

    private LocalTime startTime;

    private LocalTime endTime;

    /**
     * Duration of a single period for this day, in minutes.
     * If null, system-wide default (e.g. 30 minutes) is used.
     */
    private Integer periodDurationMinutes;
}

