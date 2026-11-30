package com.school.timetable.engine;

public class SchedulerState {

    public boolean[][][] teacherBusy;
    public boolean[][][] classBusy;
    public boolean[][][] roomBusy;

    public SchedulerState(int teachers, int classes, int rooms, int days, int periods) {

        teacherBusy = new boolean[teachers][days][periods];
        classBusy = new boolean[classes][days][periods];
        roomBusy = new boolean[rooms][days][periods];
    }

}