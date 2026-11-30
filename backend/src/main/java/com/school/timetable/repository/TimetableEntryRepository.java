package com.school.timetable.repository;

import com.school.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {

    List<TimetableEntry> findByTimetableId(Long timetableId);

    List<TimetableEntry> findByTeacherId(Long teacherId);

    List<TimetableEntry> findByClassIdAndSectionId(Long classId, Long sectionId);

    List<TimetableEntry> findByRoomId(Long roomId);

    List<TimetableEntry> findBySchoolId(Long schoolId);
    
    void deleteBySchoolId(Long schoolId);

    void deleteBySchoolIdAndClassId(Long schoolId, Long classId);

    void deleteBySchoolIdAndClassIdAndSectionId(Long schoolId, Long classId, Long sectionId);

    List<TimetableEntry> findByClassId(Long classId);
    
    List<TimetableEntry> findByTimetableIdAndLockedTrue(Long timetableId);
}