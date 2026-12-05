
package com.clearpath.service;

import com.clearpath.dto.response.AcademicAnalyticsResponse;
import com.clearpath.dto.response.DashboardResponse;
import com.clearpath.dto.response.NotificationResponse;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.User;
import com.clearpath.exception.AcademicProfileNotFoundException;
import com.clearpath.repository.BacklogRepository;
import com.clearpath.repository.StudentAcademicProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AcademicAnalyticsService academicAnalyticsService;
    private final NotificationService notificationService;
    private final StudentAcademicProfileRepository studentAcademicProfileRepository;
    private final BacklogRepository backlogRepository;

    public DashboardResponse getDashboardSummary() {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        StudentAcademicProfile profile =
                studentAcademicProfileRepository.findByUser(user)
                        .orElseThrow(AcademicProfileNotFoundException::new);

        AcademicAnalyticsResponse analytics =
                academicAnalyticsService.getStudentAnalytics();

        List<NotificationResponse> notifications =
                notificationService.getUnreadNotifications(profile);

        int activeBacklogs =
                backlogRepository.findByStudentAcademicProfileAndActive(
                        profile, true
                ).size();

        return DashboardResponse.builder()
                .studentName(user.getFullName())
                .cgpa(profile.getCgpa())
                .currentSemester(profile.getCurrentSemester())
                .averageMarks(analytics.getAverageMarks())
                .passPercentage(analytics.getPassPercentage())
                .performanceIndex(analytics.getPerformanceIndex())
                .performanceCategory(analytics.getPerformanceCategory())
                .academicRiskLevel(analytics.getAcademicRiskLevel())
                .academicRiskReason(analytics.getAcademicRiskReason())
                .analyticsStatus(analytics.getAnalyticsStatus())
                .performanceStatus(analytics.getPerformanceStatus())
                .riskStatus(analytics.getRiskStatus())
                .activeBacklogs(activeBacklogs)
                .unreadNotificationCount(notifications.size())
                .latestNotifications(notifications)
                .weakSubjects(analytics.getWeakSubjects())
                .studyPlan(analytics.getStudyPlan())
                .recommendations(analytics.getRecommendation())
                .academicReadiness(analytics.getAcademicReadiness())
                .recoveryRoadmap(analytics.getRecoveryRoadmap())
                .passProbability(analytics.getPassProbability())
                .build();
    }
}
