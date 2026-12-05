
package com.clearpath.dto.response;

import com.clearpath.entity.AcademicRiskLevel;
import com.clearpath.entity.PerformanceCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private String studentName;
    private Double cgpa;
    private Integer currentSemester;
    private Double averageMarks;
    private Double passPercentage;
    private Double performanceIndex;
    private PerformanceCategory performanceCategory;
    private AcademicRiskLevel academicRiskLevel;
    private String academicRiskReason;
    private String analyticsStatus;
    private String performanceStatus;
    private String riskStatus;
    private Integer activeBacklogs;
    private Integer unreadNotificationCount;
    private List<NotificationResponse> latestNotifications;
    private List<WeakSubjectResponse> weakSubjects;
    private List<StudyAllocationResponse> studyPlan;
    private List<String> recommendations;
    private AcademicReadinessResponse academicReadiness;
    private RecoveryRoadmapResponse recoveryRoadmap;
    private PassProbabilityResponse passProbability;
}
