package com.school.timetable.service.impl;

import com.school.timetable.dto.RoomDTO;
import com.school.timetable.entity.Room;
import com.school.timetable.repository.RoomRepository;
import com.school.timetable.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    public RoomDTO createRoom(RoomDTO dto) {

        Room room = Room.builder()
                .schoolId(dto.getSchoolId())
                .name(dto.getName())
                .capacity(dto.getCapacity())
                .type(dto.getType())
                .build();

        Room saved = roomRepository.save(room);

        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<RoomDTO> getRoomsBySchool(Long schoolId) {

        return roomRepository.findBySchoolId(schoolId)
                .stream()
                .map(r -> {
                    RoomDTO dto = new RoomDTO();
                    dto.setId(r.getId());
                    dto.setSchoolId(r.getSchoolId());
                    dto.setName(r.getName());
                    dto.setCapacity(r.getCapacity());
                    dto.setType(r.getType());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public RoomDTO updateRoom(Long id, RoomDTO dto) {

        Room room = roomRepository.findById(id)
                .orElseThrow();

        room.setName(dto.getName());
        room.setCapacity(dto.getCapacity());
        room.setType(dto.getType());

        roomRepository.save(room);

        dto.setId(room.getId());
        dto.setSchoolId(room.getSchoolId());
        return dto;
    }

    @Override
    public void deleteRoom(Long id) {

        roomRepository.deleteById(id);
    }
}