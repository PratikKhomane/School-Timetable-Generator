package com.school.timetable.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "timetable_entries",
        indexes = {
                @Index(name = "idx_teacher", columnList = "teacherId,dayOfWeek,periodIndex"),
                @Index(name = "idx_class", columnList = "classId,sectionId,dayOfWeek,periodIndex"),
                @Index(name = "idx_school", columnList = "schoolId")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimetableEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long timetableId;

    private Long schoolId;

    private Long classId;

    private Long sectionId;

    private Long subjectId;

    private Long teacherId;

    private Long roomId;

    private Integer dayOfWeek;

    private Integer periodIndex;
    
    private Boolean locked;

    /**
     * Versioning metadata – allows distinguishing entries for different
     * academic years, terms, and timetable versions.
     */
    private Long academicYearId;

    private Long termId;

    private Long timetableVersionId;
}