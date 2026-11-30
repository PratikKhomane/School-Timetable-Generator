package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "class_subject_offerings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"classId", "subjectId"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassSubjectOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private Long classId;

    private Long subjectId;

    /**
     * Optional override for periods per week for this class-subject pair.
     */
    private Integer periodsPerWeek;
}
