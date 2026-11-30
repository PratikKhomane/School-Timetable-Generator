package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.entity.Subject;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Soft constraint: core subjects (languages, science, history, geography) should appear earlier in the week.
 */
public class SubjectPriorityConstraint implements SoftConstraint {

    private final Map<Long, Integer> priorityBySubjectId;

    public SubjectPriorityConstraint(List<Subject> subjects) {
        this.priorityBySubjectId = new HashMap<>();
        if (subjects != null) {
            for (Subject subject : subjects) {
                if (subject.getId() != null) {
                    priorityBySubjectId.put(subject.getId(), computePriority(subject));
                }
            }
        }
    }

    @Override
    public int penalty(Activity activity, Slot slot, List<TimetableEntry> timetable) {
        if (activity.getSubjectId() == null) {
            return 0;
        }
        int priority = priorityBySubjectId.getOrDefault(activity.getSubjectId(), 50);
        // Lower priority number = more important → prefer earlier days (lower day index).
        return slot.getDay() * priority;
    }

    public static int computePriority(Subject subject) {
        if (subject == null) {
            return 50;
        }
        String type = safeUpper(subject.getType());
        String category = safeUpper(subject.getCategory());
        String name = safeUpper(subject.getName());

        if (type.contains("LANGUAGE") || isLanguageName(name)) {
            return 10;
        }
        if (type.contains("SCIENCE") || category.contains("SCIENCE") || name.contains("SCIENCE")) {
            return 15;
        }
        if (category.contains("HISTORY") || name.contains("HISTORY")) {
            return 20;
        }
        if (category.contains("GEOGRAPH") || name.contains("GEOGRAPH")) {
            return 20;
        }
        if (type.contains("CORE") || nameContainsCore(name)) {
            return 25;
        }
        if (type.contains("EXTRA") || category.contains("EXTRA")) {
            return 80;
        }
        if (type.contains("SPORT") || category.contains("SPORT")
                || name.contains("PHYSICAL EDUCATION") || name.contains("PHYSICAL ED")
                || name.equals("PE") || name.contains(" SPORTS") || name.startsWith("SPORTS")) {
            return 90;
        }
        return 50;
    }

    private static String safeUpper(String value) {
        return value == null ? "" : value.toUpperCase(Locale.ROOT);
    }

    private static boolean isLanguageName(String name) {
        return name.contains("ENGLISH")
                || name.contains("HINDI")
                || name.contains("MARATHI")
                || name.contains("SANSKRIT")
                || name.contains("URDU")
                || name.contains("LANGUAGE");
    }

    private static boolean nameContainsCore(String name) {
        return name.contains("MATH")
                || name.contains("SCIENCE")
                || name.contains("PHYSICS")
                || name.contains("CHEMISTRY")
                || name.contains("BIOLOGY")
                || name.contains("COMPUTER")
                || name.contains("HISTORY")
                || name.contains("GEOGRAPH")
                || name.contains("ECONOMICS")
                || name.contains("CIVICS")
                || name.contains("SOCIAL");
    }
}
