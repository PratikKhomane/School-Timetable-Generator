package com.school.timetable.engine.generator;

import org.springframework.stereotype.Component;

import com.school.timetable.engine.model.EngineClass;
import com.school.timetable.engine.result.GeneratedClassTimetable;

@Component
public class TimetableGenerator {

    public GeneratedClassTimetable generateClassTimetable(EngineClass engineClass) {

        GeneratedClassTimetable timetable = new GeneratedClassTimetable();

        timetable.setClassId(engineClass.getClassId());

        // TODO: Generation algorithm here

        return timetable;
    }
}