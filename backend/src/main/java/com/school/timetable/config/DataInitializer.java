package com.school.timetable.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.school.timetable.entity.AdminUser;
import com.school.timetable.repository.AdminUserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Override
    public void run(String... args) throws Exception {

        if (adminUserRepository.count() == 0) {

            AdminUser admin = new AdminUser();

            admin.setUsername("admin");
            admin.setPassword("admin123");

            adminUserRepository.save(admin);

            System.out.println("DEFAULT ADMIN CREATED");

        }

    }
}