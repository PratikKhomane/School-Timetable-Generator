package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subject_teaching_loads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubjectTeachingLoad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private Long subjectId;

    /**
     * Target number of periods per week for this subject
     * in the given class/section.
     */
    private Integer weeklyHours;
}

