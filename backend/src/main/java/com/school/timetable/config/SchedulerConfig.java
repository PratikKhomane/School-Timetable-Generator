package com.school.timetable.config;

import com.school.timetable.engine.SchedulerEngine;
import com.school.timetable.engine.constraint.*;
import com.school.timetable.engine.placement.SubjectDayPlanner;
import com.school.timetable.repository.TeacherPreferenceRepository;
import com.school.timetable.repository.TeacherSubjectRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class SchedulerConfig {

    @Bean
    public ConstraintManager constraintManager(TeacherSubjectRepository teacherSubjectRepository) {

        ConstraintManager manager = new ConstraintManager();

        manager.addConstraint(new TeacherConflictConstraint());
        manager.addConstraint(new ClassConflictConstraint());
        manager.addConstraint(new RoomConflictConstraint());
        manager.addConstraint(new TeacherAvailabilityConstraint());
        manager.addConstraint(new RoomTypeConstraint());
        manager.addConstraint(new TeacherWorkloadConstraint(8, 4));
        manager.addConstraint(new TeacherSubjectConstraint(teacherSubjectRepository, List.of()));
        manager.addConstraint(new ClassTeacherFirstPeriodConstraint(Map.of(), 0));
        manager.addConstraint(new TeacherTeachingLoadConstraint(List.of(), List.of()));
        manager.addConstraint(new SubjectWeeklyHoursConstraint(List.of()));
        manager.addConstraint(new SubjectOncePerDayConstraint());
        manager.addConstraint(new BreakSlotConstraint());

        return manager;
    }

    @Bean
    public SoftConstraintManager softConstraintManager(
            TeacherPreferenceRepository preferenceRepository) {

        SoftConstraintManager manager = new SoftConstraintManager();

        manager.addConstraint(new SubjectSpreadConstraint(10));
        manager.addConstraint(new TeacherPreferenceConstraint(preferenceRepository));

        return manager;
    }

    @Bean
    public SchedulerEngine schedulerEngine(
            ConstraintManager constraintManager,
            SoftConstraintManager softConstraintManager,
            SubjectDayPlanner subjectDayPlanner) {

        return new SchedulerEngine(constraintManager, softConstraintManager, subjectDayPlanner, Map.of());
    }
}
