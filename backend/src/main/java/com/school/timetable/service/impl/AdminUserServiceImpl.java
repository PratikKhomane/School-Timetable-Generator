package com.school.timetable.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.school.timetable.dto.AdminUserDTO;
import com.school.timetable.entity.AdminUser;
import com.school.timetable.repository.AdminUserRepository;
import com.school.timetable.service.AdminUserService;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Override
    public String login(AdminUserDTO dto) {

        Optional<AdminUser> user = adminUserRepository.findByUsername(dto.getUsername());

        if (user.isPresent()) {

            if (user.get().getPassword().equals(dto.getPassword())) {
                return "LOGIN_SUCCESS";
            }

        }

        return "INVALID_CREDENTIALS";
    }
}