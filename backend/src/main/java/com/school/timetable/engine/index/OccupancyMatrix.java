package com.school.timetable.engine.index;

public class OccupancyMatrix {

    private boolean[][][] teacherBusy;
    private boolean[][][] classBusy;
    private boolean[][][] roomBusy;

    private int days;
    private int periods;

    public OccupancyMatrix(int teachers, int classes, int rooms, int days, int periods) {

        this.days = days;
        this.periods = periods;

        teacherBusy = new boolean[teachers][days][periods];
        classBusy = new boolean[classes][days][periods];
        roomBusy = new boolean[rooms][days][periods];
    }

    public boolean isTeacherFree(int teacherId, int day, int period) {
        return !teacherBusy[teacherId][day][period];
    }

    public boolean isClassFree(int classId, int day, int period) {
        return !classBusy[classId][day][period];
    }

    public boolean isRoomFree(int roomId, int day, int period) {
        return !roomBusy[roomId][day][period];
    }

    public void occupy(int teacherId, int classId, int roomId, int day, int period) {

        teacherBusy[teacherId][day][period] = true;
        classBusy[classId][day][period] = true;

        if (roomId >= 0) {
            roomBusy[roomId][day][period] = true;
        }
    }

    public void release(int teacherId, int classId, int roomId, int day, int period) {

        teacherBusy[teacherId][day][period] = false;
        classBusy[classId][day][period] = false;

        if (roomId >= 0) {
            roomBusy[roomId][day][period] = false;
        }
    }
}