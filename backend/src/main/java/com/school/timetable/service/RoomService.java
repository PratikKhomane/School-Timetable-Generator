package com.school.timetable.service;

import com.school.timetable.dto.RoomDTO;

import java.util.List;

public interface RoomService {

    RoomDTO createRoom(RoomDTO dto);

    List<RoomDTO> getRoomsBySchool(Long schoolId);

    RoomDTO updateRoom(Long id, RoomDTO dto);

    void deleteRoom(Long id);
}