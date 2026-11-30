package com.school.timetable.repository;

import com.school.timetable.entity.ClassSubjectOffering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface ClassSubjectOfferingRepository extends JpaRepository<ClassSubjectOffering, Long> {

    List<ClassSubjectOffering> findByClassId(Long classId);

    List<ClassSubjectOffering> findBySchoolId(Long schoolId);

    boolean existsByClassIdAndSubjectId(Long classId, Long subjectId);

    void deleteByClassIdAndSubjectId(Long classId, Long subjectId);

    default Set<Long> findSubjectIdsByClassId(Long classId) {
        return findByClassId(classId).stream()
                .map(ClassSubjectOffering::getSubjectId)
                .collect(java.util.stream.Collectors.toSet());
    }
}
