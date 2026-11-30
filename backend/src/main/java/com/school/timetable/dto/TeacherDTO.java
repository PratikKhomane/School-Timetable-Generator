package com.school.timetable.dto;

import lombok.Data;

@Data
public class TeacherDTO {

    private Long id;

    private Long schoolId;

    private String firstName;

    private String lastName;

    private String education;

    private Integer weeklyWorkHours;

    /**
     * Qualification band label, e.g. "Math Teacher → Class 6-10".
     */
    private String qualificationLevel;

    // Optional: auto-link this teacher as class teacher for a class/section
    private Long classTeacherOfClassId;

    private Long classTeacherOfSectionId;

    private String primarySubject;

    private String secondarySubject;
}