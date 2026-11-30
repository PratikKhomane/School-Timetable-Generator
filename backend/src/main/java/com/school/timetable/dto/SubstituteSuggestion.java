package com.school.timetable.dto;

public class SubstituteSuggestion {

    private Long teacherId;
    private String teacherName;
    private int score;

    public SubstituteSuggestion(Long teacherId, String teacherName, int score) {
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.score = score;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getScore() {
        return score;
    }
}