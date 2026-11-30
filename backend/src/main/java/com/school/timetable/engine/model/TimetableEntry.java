package com.school.timetable.engine.model;

public class TimetableEntry {

    private Activity activity;
    private Slot slot;

    public TimetableEntry(Activity activity, Slot slot) {
        this.activity = activity;
        this.slot = slot;
    }

    public Activity getActivity() {
        return activity;
    }

    public Slot getSlot() {
        return slot;
    }

    public Long getClassId() {
        return activity.getClassId();
    }

    public Long getTeacherId() {
        return activity.getTeacherId();
    }

    public Long getSubjectId() {
        return activity.getSubjectId();
    }

    public int getDay() {
        return slot.getDay();
    }

    public int getPeriod() {
        return slot.getPeriod();
    }
}