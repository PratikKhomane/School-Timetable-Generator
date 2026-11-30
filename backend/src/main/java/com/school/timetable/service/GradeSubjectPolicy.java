package com.school.timetable.service;

import com.school.timetable.entity.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Maps Indian school grade bands to the subject categories expected for that class.
 *
 * Grades 5-6: combined Social Science
 * Grades 7-8: Science and Sociology (Social Studies) as separate subjects
 * Grades 9-10: Science 1/2, History, Geography, and optional Math splits (Algebra/Geometry)
 */
public final class GradeSubjectPolicy {

    private GradeSubjectPolicy() {
    }

    public static List<Subject> filterSubjectsForGrade(int gradeLevel, List<Subject> allSubjects) {

        List<Subject> matched = new ArrayList<>();

        for (Subject subject : allSubjects) {
            if (matchesGrade(gradeLevel, subject)) {
                matched.add(subject);
            }
        }

        if (gradeLevel >= 9 && gradeLevel <= 10) {
            boolean hasMathSplit = matched.stream().anyMatch(s -> {
                String c = normalize(s.getCategory());
                String n = normalize(s.getName());
                return c.contains("ALGEBRA") || c.contains("GEOMETRY")
                        || n.equals("algebra") || n.equals("geometry");
            });
            if (hasMathSplit) {
                matched.removeIf(s -> {
                    String c = normalize(s.getCategory());
                    String n = normalize(s.getName());
                    return (c.contains("MATH") && !c.contains("ALGEBRA") && !c.contains("GEOMETRY"))
                            || n.equals("mathematics") || n.equals("math");
                });
            }
        }

        return matched;
    }

    public static boolean matchesGrade(int gradeLevel, Subject subject) {

        String category = normalize(subject.getCategory());
        String name = normalize(subject.getName());

        if (gradeLevel >= 5 && gradeLevel <= 6) {
            return isCombinedSocial(category, name)
                    || isCoreSubject(category, name, gradeLevel);
        }

        if (gradeLevel >= 7 && gradeLevel <= 8) {
            return isSeparatedScience(category, name)
                    || isSociology(category, name)
                    || isCoreSubject(category, name, gradeLevel);
        }

        if (gradeLevel >= 9 && gradeLevel <= 10) {
            return isSeniorSciencePartition(category, name)
                    || isHistoryOrGeography(category, name)
                    || isMathSplit(category, name)
                    || isCoreSubject(category, name, gradeLevel);
        }

        // Other grades: include all non-partition-only subjects
        return !isPartitionOnlySubject(category, name);
    }

    private static boolean isCombinedSocial(String category, String name) {
        return category.contains("COMBINED_SOCIAL")
                || name.contains("social science")
                || name.equals("sst");
    }

    private static boolean isSeparatedScience(String category, String name) {
        if (isCombinedSocial(category, name)) {
            return false;
        }
        return category.contains("SCIENCE") && !category.contains("PART")
                || (name.equals("science") && !name.contains("social"));
    }

    private static boolean isSociology(String category, String name) {
        return category.contains("SOCIOLOGY")
                || category.contains("SOCIAL_STUDIES")
                || name.contains("sociology")
                || name.contains("social studies");
    }

    private static boolean isSeniorSciencePartition(String category, String name) {
        return category.contains("SCIENCE_1") || category.contains("SCIENCE_2")
                || category.contains("SCIENCE_PART")
                || name.contains("science 1") || name.contains("science 2")
                || name.contains("science-i") || name.contains("science-ii");
    }

    private static boolean isHistoryOrGeography(String category, String name) {
        return category.contains("HISTORY") || category.contains("GEOGRAPHY")
                || name.equals("history") || name.equals("geography");
    }

    private static boolean isMathSplit(String category, String name) {
        return category.contains("ALGEBRA") || category.contains("GEOMETRY")
                || name.equals("algebra") || name.equals("geometry");
    }

    private static boolean isCoreSubject(String category, String name, int gradeLevel) {
        if (isPartitionOnlySubject(category, name)) {
            return false;
        }
        if (category.contains("MATH") || name.equals("mathematics") || name.equals("math")) {
            // Whole math for 5-8; for 9-10 only if no algebra/geometry splits exist in catalog
            return gradeLevel <= 8;
        }
        return category.contains("LANGUAGE")
                || category.contains("CORE")
                || category.contains("EXTRA")
                || name.contains("english")
                || name.contains("hindi")
                || name.contains("marathi")
                || name.contains("sanskrit")
                || name.contains("physical education")
                || name.contains("computer");
    }

    private static boolean isPartitionOnlySubject(String category, String name) {
        return isSeniorSciencePartition(category, name)
                || isHistoryOrGeography(category, name)
                || isMathSplit(category, name);
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public static Integer parseGradeFromClassName(String className) {
        if (className == null) {
            return null;
        }
        String digits = className.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Set<String> suggestedCategoriesForGrade(int gradeLevel) {
        if (gradeLevel >= 5 && gradeLevel <= 6) {
            return Set.of("COMBINED_SOCIAL_SCIENCE", "CORE", "LANGUAGE", "MATH");
        }
        if (gradeLevel >= 7 && gradeLevel <= 8) {
            return Set.of("SCIENCE", "SOCIOLOGY", "CORE", "LANGUAGE", "MATH");
        }
        if (gradeLevel >= 9 && gradeLevel <= 10) {
            return Set.of(
                    "SCIENCE_1", "SCIENCE_2", "HISTORY", "GEOGRAPHY",
                    "ALGEBRA", "GEOMETRY", "CORE", "LANGUAGE"
            );
        }
        return Set.of("CORE", "LANGUAGE", "MATH");
    }
}
