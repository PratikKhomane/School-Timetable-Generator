package com.school.timetable.engine.model;

import java.util.Set;

public class EngineTeacher {

    private Long teacherId;
    private String teacherName;

    private int maxHoursPerWeek;

    private Set<Long> subjectsCanTeach;

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getMaxHoursPerWeek() {
        return maxHoursPerWeek;
    }

    public void setMaxHoursPerWeek(int maxHoursPerWeek) {
        this.maxHoursPerWeek = maxHoursPerWeek;
    }

    public Set<Long> getSubjectsCanTeach() {
        return subjectsCanTeach;
    }

    public void setSubjectsCanTeach(Set<Long> subjectsCanTeach) {
        this.subjectsCanTeach = subjectsCanTeach;
    }
}