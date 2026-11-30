package com.school.timetable.engine.generator;

import com.school.timetable.engine.constraint.ConstraintManager;
import com.school.timetable.engine.index.OccupancyMatrix;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.ArrayList;
import java.util.List;

public class BacktrackingScheduler {

    private final List<Activity> activities;
    private final List<Slot> slots;
    private final ConstraintManager constraintManager;

    private final List<TimetableEntry> schedule = new ArrayList<>();

    private final OccupancyMatrix matrix;

    public BacktrackingScheduler(List<Activity> activities,
                                 List<Slot> slots,
                                 ConstraintManager constraintManager) {

        this.activities = activities;
        this.slots = slots;
        this.constraintManager = constraintManager;

        int teacherCount = 100;
        int classCount = 100;
        int roomCount = 100;

        int days = 7;
        int periods = 10;

        matrix = new OccupancyMatrix(teacherCount, classCount, roomCount, days, periods);
    }

    public List<TimetableEntry> generate() {

        solve(0);

        return schedule;
    }

    private boolean solve(int index) {

        if (index == activities.size()) {
            return true;
        }

        Activity activity = activities.get(index);

        for (Slot slot : slots) {

            int day = slot.getDay();
            int period = slot.getPeriod();

            int teacherId = activity.getTeacherId().intValue();
            int classId = activity.getClassId().intValue();
            int roomId = activity.getRoomId() == null ? -1 : activity.getRoomId().intValue();

            if (!matrix.isTeacherFree(teacherId, day, period))
                continue;

            if (!matrix.isClassFree(classId, day, period))
                continue;

            if (roomId >= 0 && !matrix.isRoomFree(roomId, day, period))
                continue;

            if (!constraintManager.isValid(activity, slot, schedule))
                continue;

            matrix.occupy(teacherId, classId, roomId, day, period);

            schedule.add(new TimetableEntry(activity, slot));

            if (solve(index + 1))
                return true;

            schedule.remove(schedule.size() - 1);

            matrix.release(teacherId, classId, roomId, day, period);
        }

        return false;
    }
}