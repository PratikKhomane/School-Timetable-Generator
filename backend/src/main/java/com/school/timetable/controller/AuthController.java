package com.school.timetable.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.school.timetable.dto.AdminUserDTO;
import com.school.timetable.service.AdminUserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AdminUserService adminUserService;

    @PostMapping("/login")
    public String login(@RequestBody AdminUserDTO dto) {

        return adminUserService.login(dto);

    }
}