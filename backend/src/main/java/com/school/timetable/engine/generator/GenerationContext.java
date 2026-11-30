package com.school.timetable.engine.generator;

import com.school.timetable.engine.model.EngineTeacher;
import com.school.timetable.engine.model.EngineTimeSlot;

public class GenerationContext {

    private Long classId;
    private Long subjectId;

    private EngineTeacher teacher;

    private EngineTimeSlot slot;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public EngineTeacher getTeacher() {
        return teacher;
    }

    public void setTeacher(EngineTeacher teacher) {
        this.teacher = teacher;
    }

    public EngineTimeSlot getSlot() {
        return slot;
    }

    public void setSlot(EngineTimeSlot slot) {
        this.slot = slot;
    }
}