package com.school.timetable.controller;

import com.school.timetable.dto.DashboardAnalyticsDTO;
import com.school.timetable.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardAnalyticsController {

    private final DashboardAnalyticsService dashboardAnalyticsService;

    @GetMapping("/school/{schoolId}")
    public List<DashboardAnalyticsDTO> getAnalytics(
            @PathVariable Long schoolId) {

        return dashboardAnalyticsService.getSchoolAnalytics(schoolId);
    }
}