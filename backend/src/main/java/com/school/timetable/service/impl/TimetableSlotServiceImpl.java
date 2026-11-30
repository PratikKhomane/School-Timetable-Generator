package com.school.timetable.service.impl;

import com.school.timetable.dto.TimetableSlotDTO;
import com.school.timetable.entity.TimetableSlot;
import com.school.timetable.repository.TimetableSlotRepository;
import com.school.timetable.service.TimetableSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableSlotServiceImpl implements TimetableSlotService {

    private final TimetableSlotRepository repository;

    @Override
    public TimetableSlotDTO create(TimetableSlotDTO dto) {

        TimetableSlot slot = TimetableSlot.builder()
                .timetableId(dto.getTimetableId())
                .dayId(dto.getDayId())
                .periodId(dto.getPeriodId())
                .subjectId(dto.getSubjectId())
                .teacherId(dto.getTeacherId())
                .roomId(dto.getRoomId())
                .build();

        TimetableSlot saved = repository.save(slot);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<TimetableSlotDTO> getByTimetable(Long timetableId) {

        return repository.findByTimetableId(timetableId)
                .stream()
                .map(s -> {
                    TimetableSlotDTO dto = new TimetableSlotDTO();
                    dto.setId(s.getId());
                    dto.setTimetableId(s.getTimetableId());
                    dto.setDayId(s.getDayId());
                    dto.setPeriodId(s.getPeriodId());
                    dto.setSubjectId(s.getSubjectId());
                    dto.setTeacherId(s.getTeacherId());
                    dto.setRoomId(s.getRoomId());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}