package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TeacherWorkloadConstraint implements Constraint {

    private final int maxPeriodsPerDay;
    private final int maxContinuousPeriods;

    public TeacherWorkloadConstraint(int maxPeriodsPerDay, int maxContinuousPeriods) {
        this.maxPeriodsPerDay = maxPeriodsPerDay;
        this.maxContinuousPeriods = maxContinuousPeriods;
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        int day = slot.getDay();
        int period = slot.getPeriod();

        Set<Integer> periodsOnDay = new HashSet<>();
        for (TimetableEntry entry : timetable) {
            if (!entry.getActivity().getTeacherId().equals(activity.getTeacherId())) {
                continue;
            }
            if (entry.getSlot().getDay() != day) {
                continue;
            }
            periodsOnDay.add(entry.getSlot().getPeriod());
        }

        if (periodsOnDay.size() >= maxPeriodsPerDay) {
            return false;
        }

        periodsOnDay.add(period);
        int maxRun = longestConsecutiveRun(periodsOnDay);
        return maxRun <= maxContinuousPeriods;
    }

    private static int longestConsecutiveRun(Set<Integer> periods) {
        int maxRun = 1;
        for (int period : periods) {
            if (periods.contains(period - 1)) {
                continue;
            }
            int run = 1;
            int next = period + 1;
            while (periods.contains(next)) {
                run++;
                next++;
            }
            maxRun = Math.max(maxRun, run);
        }
        return maxRun;
    }
}
