package com.school.timetable.service.impl;

import com.school.timetable.dto.TimetableDTO;
import com.school.timetable.entity.Timetable;
import com.school.timetable.repository.TimetableRepository;
import com.school.timetable.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private final TimetableRepository repository;

    @Override
    public TimetableDTO create(TimetableDTO dto) {

        Timetable timetable = Timetable.builder()
                .schoolId(dto.getSchoolId())
                .classId(dto.getClassId())
                .sectionId(dto.getSectionId())
                .academicYear(dto.getAcademicYear())
                .generated(false)
                .build();

        Timetable saved = repository.save(timetable);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<TimetableDTO> getBySchool(Long schoolId) {

        return repository.findBySchoolId(schoolId)
                .stream()
                .map(t -> {
                    TimetableDTO dto = new TimetableDTO();
                    dto.setId(t.getId());
                    dto.setSchoolId(t.getSchoolId());
                    dto.setClassId(t.getClassId());
                    dto.setSectionId(t.getSectionId());
                    dto.setAcademicYear(t.getAcademicYear());
                    dto.setGenerated(t.getGenerated());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}