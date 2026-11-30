package com.school.timetable.repository;

import com.school.timetable.entity.SubjectTeachingLoad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectTeachingLoadRepository extends JpaRepository<SubjectTeachingLoad, Long> {

    List<SubjectTeachingLoad> findBySchoolId(Long schoolId);

    Optional<SubjectTeachingLoad> findByClassIdAndSectionIdAndSubjectId(
            Long classId,
            Long sectionId,
            Long subjectId
    );
}

