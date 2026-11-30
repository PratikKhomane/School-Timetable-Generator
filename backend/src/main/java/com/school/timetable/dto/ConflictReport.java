package com.school.timetable.dto;

import java.util.List;

public class ConflictReport {

    private Long classId;
    private String className;
    private Long sectionId;
    private String sectionName;
    private Long subjectId;
    private String subjectName;
    private List<ConstraintViolation> violations;

    public ConflictReport(Long classId,
                          Long sectionId,
                          Long subjectId,
                          List<ConstraintViolation> violations) {

        this.classId = classId;
        this.sectionId = sectionId;
        this.subjectId = subjectId;
        this.violations = violations;
    }

    public Long getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public List<ConstraintViolation> getViolations() {
        return violations;
    }
}
