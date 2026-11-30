package com.school.timetable.engine.builder;

import com.school.timetable.engine.constraint.SubjectPriorityConstraint;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.entity.Subject;
import com.school.timetable.entity.TeachingAssignment;
import com.school.timetable.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ActivityBuilder {

    private final SubjectRepository subjectRepository;

    public List<Activity> buildActivities(List<TeachingAssignment> assignments) {

        List<Activity> activities = new ArrayList<>();
        Map<Long, Integer> priorityBySubject = loadSubjectPriorities(assignments);

        for (TeachingAssignment ta : assignments) {

            Integer periods = ta.getPeriodsPerWeek();
            if (periods == null || periods <= 0) {
                continue;
            }
            for (int i = 0; i < periods; i++) {

                Activity activity = new Activity(
                        ta.getClassId(),
                        ta.getSectionId(),
                        ta.getSubjectId(),
                        ta.getTeacherId(),
                        null,
                        1
                );

                activities.add(activity);
            }
        }

        activities.sort(Comparator
                .comparingInt((Activity a) -> priorityBySubject.getOrDefault(a.getSubjectId(), 50))
                .thenComparing(Activity::getTeacherId, Comparator.nullsLast(Long::compareTo))
                .thenComparing((Activity a) -> a.getClassId() + ":" + a.getSectionId())
                .thenComparingInt(Activity::getDuration).reversed());

        return activities;
    }

    private Map<Long, Integer> loadSubjectPriorities(List<TeachingAssignment> assignments) {
        Set<Long> subjectIds = assignments.stream()
                .map(TeachingAssignment::getSubjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Integer> priorities = new HashMap<>();
        if (subjectIds.isEmpty()) {
            return priorities;
        }

        for (Subject subject : subjectRepository.findAllById(subjectIds)) {
            if (subject.getId() != null) {
                priorities.put(subject.getId(), SubjectPriorityConstraint.computePriority(subject));
            }
        }
        return priorities;
    }
}
