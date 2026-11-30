package com.school.timetable.engine.model;

import java.time.LocalTime;

public class Slot {

    private int day;
    private int period;
    private String roomType;
    private Long roomId;

    private LocalTime startTime;
    private LocalTime endTime;

    /**
     * Indicates that this slot is a non-teaching break
     * (e.g. lunch). No activities should be scheduled here.
     */
    private boolean breakPeriod;

    public Slot() {
    }

    public Slot(int day, int period, Long roomId, String roomType) {
        this(day, period, roomId, roomType, null, null);
    }

    public Slot(int day,
                int period,
                Long roomId,
                String roomType,
                LocalTime startTime,
                LocalTime endTime) {
        this.day = day;
        this.period = period;
        this.roomId = roomId;
        this.roomType = roomType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getDay() {
        return day;
    }

    public int getPeriod() {
        return period;
    }
    
    public Long getRoomId() {
        return roomId;
    }

    public String getRoomType() {
        return roomType;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isBreak() {
        return breakPeriod;
    }

    public void setBreak(boolean breakPeriod) {
        this.breakPeriod = breakPeriod;
    }
}