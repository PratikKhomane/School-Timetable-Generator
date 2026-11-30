package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "subjects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private String name;

    private String type;
    // CORE, LANGUAGE, EXTRA, COMBINED_SOCIAL_SCIENCE, SCIENCE, SOCIOLOGY, etc.

    /**
     * Fine-grained category for grade-band subject selection during timetable generation.
     * Examples: COMBINED_SOCIAL_SCIENCE, SCIENCE, SCIENCE_1, SCIENCE_2, HISTORY, GEOGRAPHY, ALGEBRA, GEOMETRY
     */
    private String category;

    // Number of periods per week in the standard configuration
    @Column(name = "weekly_hours")
    private Integer periodsPerWeek;
}