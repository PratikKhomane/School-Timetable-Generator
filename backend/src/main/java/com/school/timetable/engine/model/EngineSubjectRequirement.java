package com.school.timetable.engine.model;

public class EngineSubjectRequirement {

    private Long subjectId;
    private String subjectName;

    private int periodsPerWeek;

    private boolean lab;
    private boolean doublePeriod;

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getPeriodsPerWeek() {
        return periodsPerWeek;
    }

    public void setPeriodsPerWeek(int periodsPerWeek) {
        this.periodsPerWeek = periodsPerWeek;
    }

    public boolean isLab() {
        return lab;
    }

    public void setLab(boolean lab) {
        this.lab = lab;
    }

    public boolean isDoublePeriod() {
        return doublePeriod;
    }

    public void setDoublePeriod(boolean doublePeriod) {
        this.doublePeriod = doublePeriod;
    }
}