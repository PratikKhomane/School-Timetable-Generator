package com.school.timetable.engine.util;

import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.entity.Room;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InputStatisticsBuilder {

    public static int calculateTeacherCount(List<TeachingAssignment> assignments) {

        Set<Long> teachers = new HashSet<>();

        for (TeachingAssignment ta : assignments) {
            teachers.add(ta.getTeacherId());
        }

        return teachers.size() + 5; // buffer to avoid index overflow
    }

    public static int calculateClassCount(List<TeachingAssignment> assignments) {

        Set<Long> classes = new HashSet<>();

        for (TeachingAssignment ta : assignments) {
            classes.add(ta.getClassId());
        }

        return classes.size() + 5;
    }

    public static int calculateRoomCount(List<Room> rooms) {

        if (rooms == null || rooms.isEmpty()) {
            return 5; // fallback safety buffer
        }

        return rooms.size();
    }
}