package com.school.timetable.engine.builder;

import java.time.format.DateTimeFormatter;

import com.school.timetable.engine.model.Slot;
import com.school.timetable.entity.Day;
import com.school.timetable.entity.Period;
import com.school.timetable.entity.SchoolScheduleConfig;
import com.school.timetable.entity.WorkingDayConfig;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class SlotBuilder {

    public List<Slot> buildSlots(int daysPerWeek, int periodsPerDay) {
        return buildSlots(daysPerWeek, periodsPerDay, Collections.emptySet());
    }

    public List<Slot> buildSlots(int daysPerWeek, int periodsPerDay, Set<Integer> breakPeriodIndices) {

        List<Slot> slots = new ArrayList<>();

        for (int d = 0; d < daysPerWeek; d++) {

            for (int p = 0; p < periodsPerDay; p++) {

                LocalTime start = LocalTime.of(8, 0).plusMinutes((long) p * 30);
                LocalTime end = start.plusMinutes(30);

                Slot slot = new Slot(d, p, null, null, start, end);
                slot.setBreak(breakPeriodIndices.contains(p));

                slots.add(slot);
            }
        }

        return slots;
    }

    public List<Slot> buildSlots(SchoolScheduleConfig config, List<WorkingDayConfig> workingDays) {

        if (workingDays == null || workingDays.isEmpty()) {
            return buildSlots(config.getDaysPerWeek(), config.getPeriodsPerDay());
        }

        return buildSlotsFromWorkingDays(workingDays);
    }

    public List<Slot> buildSlotsFromWorkingDays(List<WorkingDayConfig> workingDays) {
        return buildSlotsFromWorkingDays(workingDays, Collections.emptySet());
    }

    public List<Slot> buildSlotsFromWorkingDays(List<WorkingDayConfig> workingDays,
                                                Set<Integer> breakPeriodIndices) {

        if (workingDays == null || workingDays.isEmpty()) {
            return List.of();
        }

        List<Slot> slots = new ArrayList<>();
        int defaultDuration = 30;
        int dayIndex = 0;

        for (WorkingDayConfig dayConfig : workingDays) {

            LocalTime startTime = dayConfig.getStartTime();
            LocalTime endTime = dayConfig.getEndTime();

            if (startTime == null || endTime == null) {
                dayIndex++;
                continue;
            }

            int durationMinutes = dayConfig.getPeriodDurationMinutes() != null
                    ? dayConfig.getPeriodDurationMinutes()
                    : defaultDuration;

            int totalMinutes = (int) Duration.between(startTime, endTime).toMinutes();
            int periods = totalMinutes / durationMinutes;

            for (int p = 0; p < periods; p++) {

                LocalTime start = startTime.plusMinutes((long) p * durationMinutes);
                LocalTime end = start.plusMinutes(durationMinutes);

                Slot slot = new Slot(dayIndex, p, null, null, start, end);
                slot.setBreak(breakPeriodIndices.contains(p));

                slots.add(slot);
            }

            dayIndex++;
        }

        return slots;
    }

    public List<Slot> buildSlotsFromDays(List<Day> days, int defaultPeriodsPerDay) {
        return buildSlotsFromDays(days, defaultPeriodsPerDay, Collections.emptyList());
    }

    public List<Slot> buildSlotsFromDays(List<Day> days,
                                         int defaultPeriodsPerDay,
                                         List<Period> periodTemplate) {

        if (days == null || days.isEmpty()) {
            return List.of();
        }

        List<Day> workingDays = days.stream()
                .filter(day -> !Boolean.FALSE.equals(day.getWorkingDay()))
                .sorted(Comparator.comparingInt(day ->
                        day.getOrderIndex() != null ? day.getOrderIndex() : Integer.MAX_VALUE))
                .toList();

        List<Period> sortedTemplate = sortedPeriods(periodTemplate);
        List<Slot> slots = new ArrayList<>();
        int dayIndex = 0;

        for (Day day : workingDays) {
            int teachingTarget = day.getPeriodsPerDay() != null
                    ? day.getPeriodsPerDay()
                    : defaultPeriodsPerDay;

            if (sortedTemplate.isEmpty()) {
                for (int p = 0; p < teachingTarget; p++) {
                    slots.add(createSlot(dayIndex, p, false, null, null));
                }
            } else {
                int columnIndex = 0;
                int teachingPlaced = 0;

                for (Period period : sortedTemplate) {
                    boolean isBreak = Boolean.TRUE.equals(period.getBreakPeriod());

                    if (isBreak) {
                        slots.add(createSlot(
                                dayIndex,
                                columnIndex,
                                true,
                                parseTime(period.getStartTime()),
                                parseTime(period.getEndTime())));
                        columnIndex++;
                        continue;
                    }

                    if (teachingPlaced < teachingTarget) {
                        slots.add(createSlot(
                                dayIndex,
                                columnIndex,
                                false,
                                parseTime(period.getStartTime()),
                                parseTime(period.getEndTime())));
                        columnIndex++;
                        teachingPlaced++;
                    }
                }

                while (teachingPlaced < teachingTarget) {
                    slots.add(createSlot(dayIndex, columnIndex, false, null, null));
                    columnIndex++;
                    teachingPlaced++;
                }
            }

            dayIndex++;
        }

        return slots;
    }

    public static List<Period> sortedPeriods(List<Period> periods) {
        if (periods == null || periods.isEmpty()) {
            return List.of();
        }

        return periods.stream()
                .sorted(Comparator.comparingInt(period ->
                        period.getOrderIndex() != null ? period.getOrderIndex() : Integer.MAX_VALUE))
                .toList();
    }

    public static int firstTeachingPeriodIndex(List<Period> periods) {
        List<Period> sorted = sortedPeriods(periods);
        int index = 0;

        for (Period period : sorted) {
            if (!Boolean.TRUE.equals(period.getBreakPeriod())) {
                return index;
            }
            index++;
        }

        return 0;
    }

    public static Set<Integer> breakIndicesFromPeriods(List<Period> periods) {
        Set<Integer> breakIndices = new HashSet<>();
        List<Period> sorted = sortedPeriods(periods);

        for (int i = 0; i < sorted.size(); i++) {
            if (Boolean.TRUE.equals(sorted.get(i).getBreakPeriod())) {
                breakIndices.add(i);
            }
        }

        return breakIndices;
    }

    private static Slot createSlot(int dayIndex,
                                   int periodIndex,
                                   boolean isBreak,
                                   LocalTime start,
                                   LocalTime end) {

        LocalTime slotStart = start != null ? start : LocalTime.of(8, 0).plusMinutes((long) periodIndex * 30);
        LocalTime slotEnd = end != null ? end : slotStart.plusMinutes(30);

        Slot slot = new Slot(dayIndex, periodIndex, null, null, slotStart, slotEnd);
        slot.setBreak(isBreak);
        return slot;
    }

    // private static LocalTime parseTime(String value) {
    //     if (value == null || value.isBlank()) {
    //         return null;
    //     }

    //     return LocalTime.parse(value.trim());
    // }

    private static final DateTimeFormatter FLEXIBLE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("H:mm[:ss]");

    private static LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return LocalTime.parse(value.trim(), FLEXIBLE_TIME_FORMATTER);
    }
}
