package com.school.timetable.engine.constraint;

import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;

import java.util.List;
import java.util.Map;

/**
 * Hard rule (ASC-style): the class teacher must take the first teaching period
 * of every working day for their assigned class/section.
 */
public class ClassTeacherFirstPeriodConstraint implements Constraint {

    private final Map<String, Long> classTeacherBySection;
    private final int firstTeachingPeriodIndex;

    public ClassTeacherFirstPeriodConstraint(Map<String, Long> classTeacherBySection,
                                             int firstTeachingPeriodIndex) {
        this.classTeacherBySection = classTeacherBySection;
        this.firstTeachingPeriodIndex = firstTeachingPeriodIndex;
    }

    @Override
    public boolean isValid(Activity activity, Slot slot, List<TimetableEntry> timetable) {

        if (slot.isBreak() || slot.getPeriod() != firstTeachingPeriodIndex) {
            return true;
        }

        String sectionKey = sectionKey(activity.getClassId(), activity.getSectionId());
        Long expectedTeacherId = classTeacherBySection.get(sectionKey);

        if (expectedTeacherId != null) {
            // This section's first period must be its class teacher.
            return expectedTeacherId.equals(activity.getTeacherId());
        }

        // A class teacher must not open first period for any other section.
        for (Map.Entry<String, Long> entry : classTeacherBySection.entrySet()) {
            if (entry.getValue().equals(activity.getTeacherId())) {
                return sectionKey.equals(entry.getKey());
            }
        }

        return true;
    }

    public Map<String, Long> getClassTeacherBySection() {
        return classTeacherBySection;
    }

    public int getFirstTeachingPeriodIndex() {
        return firstTeachingPeriodIndex;
    }

    public static String sectionKey(Long classId, Long sectionId) {
        return classId + ":" + sectionId;
    }
}
