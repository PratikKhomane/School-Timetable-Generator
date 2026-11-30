package com.school.timetable.service;

import com.school.timetable.dto.DashboardAnalyticsDTO;

import java.util.List;

public interface DashboardAnalyticsService {

    List<DashboardAnalyticsDTO> getSchoolAnalytics(Long schoolId);
}