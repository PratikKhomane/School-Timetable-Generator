package com.school.timetable.engine.result;

import java.util.Map;

import com.school.timetable.engine.model.EngineTimeSlot;

public class GeneratedClassTimetable {

    private Long classId;

    private Map<EngineTimeSlot, TimetableEntry> entries;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Map<EngineTimeSlot, TimetableEntry> getEntries() {
        return entries;
    }

    public void setEntries(Map<EngineTimeSlot, TimetableEntry> entries) {
        this.entries = entries;
    }
}