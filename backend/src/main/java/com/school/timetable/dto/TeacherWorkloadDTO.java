package com.school.timetable.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TeacherWorkloadDTO {

    private Long teacherId;
    private String teacherName;
    private Long subjectId;
    private String subjectName;
    private Long classId;
    private String className;
    private Long sectionId;
    private String sectionName;

    private Integer weeklyPeriods;
    private Long scheduledPeriods;
    private Long remainingPeriods;

    public TeacherWorkloadDTO(Long teacherId,
                              Long subjectId,
                              Long classId,
                              Long sectionId,
                              Integer weeklyPeriods,
                              Long scheduledPeriods) {

        this.teacherId = teacherId;
        this.subjectId = subjectId;
        this.classId = classId;
        this.sectionId = sectionId;
        this.weeklyPeriods = weeklyPeriods;
        this.scheduledPeriods = scheduledPeriods;
        this.remainingPeriods = weeklyPeriods == null ? 0L : weeklyPeriods - scheduledPeriods;
    }
}
