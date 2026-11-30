package com.school.timetable.controller;

import com.school.timetable.dto.RoomDTO;
import com.school.timetable.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public RoomDTO create(@RequestBody RoomDTO dto) {
        return roomService.createRoom(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<RoomDTO> getBySchool(@PathVariable Long schoolId) {
        return roomService.getRoomsBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public RoomDTO update(@PathVariable Long id, @RequestBody RoomDTO dto) {
        return roomService.updateRoom(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
}