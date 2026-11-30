package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teachers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private String firstName;

    private String lastName;

    private String education;

    private Integer weeklyWorkHours;

    /**
     * Describes the teacher's qualification band, e.g.
     * "Math Teacher (Class 6-10)" or "Senior Math Teacher (Class 11-12)".
     */
    private String qualificationLevel;

    private String primarySubject;

    private String secondarySubject;
}