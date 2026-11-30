package com.school.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "teacher_preferences")
public class TeacherPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long teacherId;

    private Integer dayOfWeek;

    private Integer periodIndex;

    private String preferenceType;

    public Long getTeacherId() {
        return teacherId;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public Integer getPeriodIndex() {
        return periodIndex;
    }

    public String getPreferenceType() {
        return preferenceType;
    }
}