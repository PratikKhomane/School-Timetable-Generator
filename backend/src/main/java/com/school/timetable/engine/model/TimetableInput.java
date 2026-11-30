package com.school.timetable.engine.model;

import java.util.List;

public class TimetableInput {

    private List<Activity> activities;
    private List<Slot> slots;

    private int teacherCount;
    private int classCount;
    private int roomCount;
    private int days;
    private int periodsPerDay;

    public TimetableInput(
            List<Activity> activities,
            List<Slot> slots,
            int teacherCount,
            int classCount,
            int roomCount,
            int days,
            int periodsPerDay
    ) {
        this.activities = activities;
        this.slots = slots;
        this.teacherCount = teacherCount;
        this.classCount = classCount;
        this.roomCount = roomCount;
        this.days = days;
        this.periodsPerDay = periodsPerDay;
    }

    public List<Activity> getActivities() {
        return activities;
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public int getTeacherCount() {
        return teacherCount;
    }

    public int getClassCount() {
        return classCount;
    }

    public int getRoomCount() {
        return roomCount;
    }

    public int getDays() {
        return days;
    }

    public int getPeriodsPerDay() {
        return periodsPerDay;
    }
}