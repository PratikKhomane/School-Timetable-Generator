package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One subject in one class/section: at most 2 periods on the same day (doubles allowed).
 * Never 3 of the same subject — even if the teacher also teaches other subjects there.
 * (Teacher may still take a 3rd period that day via a different subject; see
 * {@link TeacherSectionDayLoadConstraint}.)
 */
public class SubjectOncePerDayConstraint implements Constraint {

    private static final int MAX_PER_SUBJECT_PER_DAY = 2;

    private final Map<String, Integer> weeklyPeriodsBySubject;
    private final int workingDays;

    public SubjectOncePerDayConstraint(List<Activity> activities, int workingDays) {
        this.workingDays = Math.max(1, workingDays);
        this.weeklyPeriodsBySubject = new HashMap<>();
        if (activities != null) {
            for (Activity activity : activities) {
                if (activity.getSubjectId() == null) {
                    continue;
                }
                String key = subjectKey(
                        activity.getClassId(),
                        activity.getSectionId(),
                        activity.getSubjectId());
                weeklyPeriodsBySubject.merge(key, 1, Integer::sum);
            }
        }
    }

    /** Default for legacy scheduler bean — allows up to 2 per day. */
    public SubjectOncePerDayConstraint() {
        this.workingDays = 6;
        this.weeklyPeriodsBySubject = Map.of();
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {
        if (activity.getSubjectId() == null) {
            return true;
        }

        int day = slot.getDay();
        int maxPerDay = maxPerDayFor(activity);

        int sameSubjectOnDay = 0;
        for (TimetableEntry entry : timetable) {
            if (entry.getDay() == day
                    && entry.getClassId().equals(activity.getClassId())
                    && entry.getActivity().getSectionId().equals(activity.getSectionId())
                    && activity.getSubjectId().equals(entry.getSubjectId())) {
                sameSubjectOnDay++;
            }
        }

        return sameSubjectOnDay + 1 <= maxPerDay;
    }

    private int maxPerDayFor(Activity activity) {
        String key = subjectKey(
                activity.getClassId(),
                activity.getSectionId(),
                activity.getSubjectId());
        int weeklyPeriods = weeklyPeriodsBySubject.getOrDefault(key, 1);
        if (weeklyPeriods <= 1) {
            return 1;
        }
        return MAX_PER_SUBJECT_PER_DAY;
    }

    public static String subjectKey(Long classId, Long sectionId, Long subjectId) {
        return classId + ":" + sectionId + ":" + subjectId;
    }
}
