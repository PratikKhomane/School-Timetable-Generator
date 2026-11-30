package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "timetables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Timetable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private String academicYear;

    @Column(name = "is_generated")
    private Boolean generated;

    private LocalDateTime generatedAt;

}