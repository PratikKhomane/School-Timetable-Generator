package com.school.timetable.dto;

import lombok.Data;

@Data
public class TimetableGenerationRequest {

    /**
     * When true, room conflict and room type constraints are skipped during generation.
     */
    private boolean excludeRoomConstraints = false;

    /**
     * Optional: generate only for a specific class. When null, all classes are included.
     */
    private Long classId;

    /**
     * Optional: generate only for a specific section (requires classId). When null, all sections
     * of the selected class are included.
     */
    private Long sectionId;
}
