package com.school.timetable.engine.model;

import java.util.List;

public class EngineClass {

    private Long classId;
    private String className;

    private List<EngineSubjectRequirement> subjectRequirements;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<EngineSubjectRequirement> getSubjectRequirements() {
        return subjectRequirements;
    }

    public void setSubjectRequirements(List<EngineSubjectRequirement> subjectRequirements) {
        this.subjectRequirements = subjectRequirements;
    }
}