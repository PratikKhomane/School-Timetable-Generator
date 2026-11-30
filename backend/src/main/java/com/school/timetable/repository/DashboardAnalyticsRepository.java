package com.school.timetable.repository;

import com.school.timetable.dto.DashboardAnalyticsDTO;
import com.school.timetable.entity.TeachingAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DashboardAnalyticsRepository
        extends JpaRepository<TeachingAssignment, Long> {

    @Query("""
        SELECT new com.school.timetable.dto.DashboardAnalyticsDTO(
            ta.teacherId,
            ta.subjectId,
            ta.classId,
            ta.sectionId,
            ta.periodsPerWeek,
            COUNT(te.id)
        )
        FROM TeachingAssignment ta
        LEFT JOIN TimetableEntry te
            ON te.teacherId = ta.teacherId
            AND te.subjectId = ta.subjectId
            AND te.classId = ta.classId
            AND te.sectionId = ta.sectionId
        WHERE ta.schoolId = :schoolId
        GROUP BY ta.teacherId,
                 ta.subjectId,
                 ta.classId,
                 ta.sectionId,
                 ta.periodsPerWeek
    """)
    List<DashboardAnalyticsDTO> getAnalytics(Long schoolId);
}