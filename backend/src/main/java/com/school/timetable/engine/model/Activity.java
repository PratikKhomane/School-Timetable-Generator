package com.school.timetable.engine.model;

import java.util.List;

public class Activity {

    private Long classId;
    private Long sectionId;
    private Long subjectId;
    private Long teacherId;
    private Long roomId;

    private int duration; // periods (1 or 2 for lab)
    private List<Integer> unavailablePeriods;
    public Activity() {
    }

    public Activity(Long classId, Long sectionId, Long subjectId,
                    Long teacherId, Long roomId, int duration) {
        this.classId = classId;
        this.sectionId = sectionId;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.roomId = roomId;
        this.duration = duration;
    }

    public Long getClassId() {
        return classId;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public int getDuration() {
        return duration;
    }
    public List<Integer> getUnavailablePeriods() {
        return unavailablePeriods;
    }
}