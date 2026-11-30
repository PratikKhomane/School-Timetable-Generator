package com.school.timetable.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DashboardAnalyticsDTO {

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
    private Double utilizationPercentage;

    public DashboardAnalyticsDTO(Long teacherId,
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

        int weekly = weeklyPeriods == null ? 0 : weeklyPeriods;
        long scheduled = scheduledPeriods == null ? 0L : scheduledPeriods;
        this.remainingPeriods = (long) weekly - scheduled;

        if (weekly == 0) {
            this.utilizationPercentage = 0.0;
        } else {
            this.utilizationPercentage = (scheduled * 100.0) / weekly;
        }
    }
}
