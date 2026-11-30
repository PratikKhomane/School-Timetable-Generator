package com.school.timetable.repository;

import com.school.timetable.entity.TeachingAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.school.timetable.dto.TeacherWorkloadDTO;

import java.util.List;

public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Long> {

    List<TeachingAssignment> findBySchoolId(Long schoolId);

    List<TeachingAssignment> findByClassId(Long classId);
    
    @Query("""
            SELECT new com.school.timetable.dto.TeacherWorkloadDTO(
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
            GROUP BY ta.teacherId, ta.subjectId, ta.classId, ta.sectionId, ta.periodsPerWeek
        """)
        List<TeacherWorkloadDTO> getTeacherWorkload(Long schoolId);
    
   
}