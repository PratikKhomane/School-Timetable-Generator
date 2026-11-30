package com.school.timetable.engine.model;

public class EngineTimeSlot {

    private int day;
    private int period;

    public EngineTimeSlot(int day, int period) {
        this.day = day;
        this.period = period;
    }

    public int getDay() {
        return day;
    }

    public int getPeriod() {
        return period;
    }
}