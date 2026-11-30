package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teaching_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeachingAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private Long subjectId;

    private Long teacherId;

    @Column(name = "hours_per_week")
    private Integer periodsPerWeek;

    private Boolean labRequired;
}