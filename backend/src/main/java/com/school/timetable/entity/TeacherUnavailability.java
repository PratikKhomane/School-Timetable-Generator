package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teacher_unavailability")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherUnavailability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private Long teacherId;

    private Long dayId;

    private Long periodId;
}