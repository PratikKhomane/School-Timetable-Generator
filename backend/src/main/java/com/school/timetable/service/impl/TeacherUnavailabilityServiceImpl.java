package com.school.timetable.service.impl;

import com.school.timetable.dto.TeacherUnavailabilityDTO;
import com.school.timetable.entity.TeacherUnavailability;
import com.school.timetable.repository.TeacherUnavailabilityRepository;
import com.school.timetable.service.TeacherUnavailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherUnavailabilityServiceImpl implements TeacherUnavailabilityService {

    private final TeacherUnavailabilityRepository repository;

    @Override
    public TeacherUnavailabilityDTO create(TeacherUnavailabilityDTO dto) {
        TeacherUnavailability entity = TeacherUnavailability.builder()
                .schoolId(dto.getSchoolId())
                .teacherId(dto.getTeacherId())
                .dayId(dto.getDayId())
                .periodId(dto.getPeriodId())
                .build();

        return toDto(repository.save(entity));
    }

    @Override
    public TeacherUnavailabilityDTO update(Long id, TeacherUnavailabilityDTO dto) {
        TeacherUnavailability entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unavailability " + id + " not found"));

        entity.setSchoolId(dto.getSchoolId() != null ? dto.getSchoolId() : entity.getSchoolId());
        entity.setTeacherId(dto.getTeacherId() != null ? dto.getTeacherId() : entity.getTeacherId());
        entity.setDayId(dto.getDayId() != null ? dto.getDayId() : entity.getDayId());
        entity.setPeriodId(dto.getPeriodId() != null ? dto.getPeriodId() : entity.getPeriodId());

        return toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Unavailability " + id + " not found");
        }
        repository.deleteById(id);
    }

    @Override
    public List<TeacherUnavailabilityDTO> getByTeacher(Long teacherId) {
        return repository.findByTeacherId(teacherId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private TeacherUnavailabilityDTO toDto(TeacherUnavailability entity) {
        TeacherUnavailabilityDTO dto = new TeacherUnavailabilityDTO();
        dto.setId(entity.getId());
        dto.setSchoolId(entity.getSchoolId());
        dto.setTeacherId(entity.getTeacherId());
        dto.setDayId(entity.getDayId());
        dto.setPeriodId(entity.getPeriodId());
        return dto;
    }
}
