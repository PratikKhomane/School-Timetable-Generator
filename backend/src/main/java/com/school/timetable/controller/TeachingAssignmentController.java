// package com.school.timetable.controller;

// import com.school.timetable.dto.TeachingAssignmentDTO;
// import com.school.timetable.service.TeachingAssignmentService;
// import lombok.RequiredArgsConstructor;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// @RestController
// @RequestMapping("/api/assignments")
// @RequiredArgsConstructor
// @CrossOrigin(origins = "*")
// public class TeachingAssignmentController {

//     private final TeachingAssignmentService service;

//     @PostMapping
//     public TeachingAssignmentDTO create(@RequestBody TeachingAssignmentDTO dto) {
//         return service.createAssignment(dto);
//     }

//     @GetMapping("/school/{schoolId}")
//     public List<TeachingAssignmentDTO> getBySchool(@PathVariable Long schoolId) {
//         return service.getAssignmentsBySchool(schoolId);
//     }
// }

package com.school.timetable.controller;

import com.school.timetable.dto.TeachingAssignmentDTO;
import com.school.timetable.service.TeachingAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class TeachingAssignmentController {

    private final TeachingAssignmentService service;

    @PostMapping
    public TeachingAssignmentDTO create(@RequestBody TeachingAssignmentDTO dto) {
        return service.createAssignment(dto);
    }

    @GetMapping("/school/{schoolId}")
    public List<TeachingAssignmentDTO> getBySchool(@PathVariable Long schoolId) {
        return service.getAssignmentsBySchool(schoolId);
    }

    @PutMapping("/{id}")
    public TeachingAssignmentDTO update(@PathVariable Long id, @RequestBody TeachingAssignmentDTO dto) {
        return service.updateAssignment(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
}