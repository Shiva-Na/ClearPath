
package com.clearpath.service;

import com.clearpath.dto.response.AcademicAnalyticsResponse;
import com.clearpath.dto.response.AcademicReadinessResponse;
import com.clearpath.dto.response.AcademicRiskAssessment;
import com.clearpath.dto.response.RecoveryRoadmapResponse;
import com.clearpath.dto.response.StudyAllocationResponse;
import com.clearpath.dto.response.WeakSubjectResponse;
import com.clearpath.entity.AcademicRiskLevel;
import com.clearpath.entity.Backlog;
import com.clearpath.entity.ExamAttempt;
import com.clearpath.entity.NotificationType;
import com.clearpath.entity.PerformanceCategory;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.User;
import com.clearpath.exception.AcademicProfileNotFoundException;
import com.clearpath.repository.BacklogRepository;
import com.clearpath.repository.ExamAttemptRepository;
import com.clearpath.repository.StudentAcademicProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AcademicAnalyticsService {

    private final StudentAcademicProfileRepository studentAcademicProfileRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final BacklogRepository backlogRepository;
    private final PerformanceCalculationService performanceCalculationService;
    private final AcademicRiskService academicRiskService;
    private final RecommendationService recommendationService;
    private final WeakSubjectAnalysisService weakSubjectAnalysisService;
    private final StudyAllocationService studyAllocationService;
    private final BacklogRecoveryRoadmapService backlogRecoveryRoadmapService;
    private final PassProbabilityService passProbabilityService;
    private final NotificationService notificationService;

    public AcademicAnalyticsResponse getStudentAnalytics() {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        StudentAcademicProfile profile =
                studentAcademicProfileRepository.findByUser(user)
                        .orElseThrow(AcademicProfileNotFoundException::new);

        List<ExamAttempt> allAttempts =
                examAttemptRepository.findByStudentAcademicProfile(profile);

        if (allAttempts == null) {
            allAttempts = new ArrayList<>();
        }

        List<ExamAttempt> latestAttempts =
                getLatestAttemptPerSubject(allAttempts);

        List<Backlog> activeBacklogs =
                backlogRepository.findByStudentAcademicProfileAndActive(
                        profile, true
                );

        if (activeBacklogs == null) {
            activeBacklogs = new ArrayList<>();
        }

        int backlogCount = activeBacklogs.size();

        Double cgpa = profile.getCgpa();
        Double averageMarks = null;
        Double passPercentage = null;
        Double performanceIndex = null;

        PerformanceCategory performanceCategory = null;
        AcademicRiskLevel riskLevel = null;
        String riskReason = null;

        String analyticsStatus = latestAttempts.isEmpty()
                ? "NO_EXAM_DATA" : "AVAILABLE";

        String performanceStatus = "NOT_ENOUGH_DATA";
        String riskStatus = "NOT_ENOUGH_DATA";

        if (!latestAttempts.isEmpty()) {

            List<Double> marks = latestAttempts.stream()
                    .map(ExamAttempt::getTotalMarks)
                    .filter(Objects::nonNull)
                    .toList();

            if (!marks.isEmpty()) {
                averageMarks =
                        performanceCalculationService.calculateAverageMarks(marks);
            }

            List<ExamAttempt> knownOutcomes = latestAttempts.stream()
                    .filter(a -> a.getPassed() != null)
                    .toList();

            if (!knownOutcomes.isEmpty()) {

                int passed = (int) knownOutcomes.stream()
                        .filter(a -> Boolean.TRUE.equals(a.getPassed()))
                        .count();

                passPercentage =
                        performanceCalculationService.calculatePassPercentage(
                                knownOutcomes.size(), passed
                        );
            }
        }

        List<WeakSubjectResponse> weakSubjects =
                weakSubjectAnalysisService.analyze(allAttempts);

        List<StudyAllocationResponse> studyPlan =
                studyAllocationService.generateStudyPlan(
                        weakSubjects, activeBacklogs
                );

        if (cgpa != null && passPercentage != null) {

            performanceIndex =
                    performanceCalculationService.calculateAcademicPerformanceIndex(
                            cgpa, passPercentage, backlogCount
                    );

            performanceCategory =
                    performanceCalculationService.classifyPerformance(
                            performanceIndex
                    );

            performanceStatus = "AVAILABLE";
        }

        AcademicRiskAssessment risk =
                academicRiskService.evaluateRisk(
                        cgpa, passPercentage, backlogCount
                );

        if (risk != null) {
            riskLevel = risk.getRiskLevel();
            riskReason = risk.getRiskReason();
            riskStatus = "AVAILABLE";
        }

        AcademicReadinessResponse readiness =
                buildReadiness(passPercentage);

        var passProbability = (cgpa != null && passPercentage != null)
                ? passProbabilityService.calculatePassProbability(
                cgpa, passPercentage, backlogCount)
                : null;

        List<String> recommendations =
                recommendationService.generateRecommendations(
                        cgpa, passPercentage, backlogCount, weakSubjects
                );

        RecoveryRoadmapResponse roadmap =
                backlogRecoveryRoadmapService.generateRoadmap(activeBacklogs);

        // Generate notifications using the existing analytics results.
        createAnalyticsNotifications(
                profile, weakSubjects, riskLevel, riskReason, roadmap
        );

        return AcademicAnalyticsResponse.builder()
                .averageMarks(averageMarks)
                .passPercentage(passPercentage)
                .cgpa(cgpa)
                .performanceIndex(performanceIndex)
                .performanceCategory(performanceCategory)
                .academicRiskLevel(riskLevel)
                .academicRiskReason(riskReason)
                .analyticsStatus(analyticsStatus)
                .performanceStatus(performanceStatus)
                .riskStatus(riskStatus)
                .recommendation(recommendations)
                .weakSubjects(weakSubjects)
                .studyPlan(studyPlan)
                .academicReadiness(readiness)
                .recoveryRoadmap(roadmap)
                .passProbability(passProbability)
                .build();
    }

    private void createAnalyticsNotifications(
            StudentAcademicProfile profile,
            List<WeakSubjectResponse> weakSubjects,
            AcademicRiskLevel riskLevel,
            String riskReason,
            RecoveryRoadmapResponse roadmap) {

        // 1. Weak subject notifications
        if (weakSubjects != null) {

            for (WeakSubjectResponse subject : weakSubjects) {

                if (subject == null || subject.getSubjectName() == null) {
                    continue;
                }

                String title = "Weak subject: " + subject.getSubjectName();

                String message =
                        "Your latest recorded attempt in "
                                + subject.getSubjectName()
                                + " is marked as unsuccessful. Review this subject in your study plan.";

                notificationService.createNotificationIfNotExists(
                        profile,
                        title,
                        message,
                        NotificationType.WEAK_SUBJECT
                );
            }
        }

        // 2. Academic risk notifications
        if (riskLevel == AcademicRiskLevel.HIGH
                || riskLevel == AcademicRiskLevel.CRITICAL) {

            String title = "Academic risk alert";

            String message = riskReason != null
                    ? riskReason
                    : "Your academic risk level is " + riskLevel
                    + ". Review your academic recovery plan.";

            notificationService.createNotificationIfNotExists(
                    profile,
                    title,
                    message,
                    NotificationType.ACADEMIC_RISK
            );
        }

        // 3. Backlog recovery roadmap notification
        if (roadmap != null
                && roadmap.getTotalActiveBacklogs() != null
                && roadmap.getTotalActiveBacklogs() > 0) {

            String title = "Backlog recovery roadmap";

            String message =
                    "You have " + roadmap.getTotalActiveBacklogs()
                            + " active backlogs. Your estimated recovery cycles: "
                            + (roadmap.getEstimatedRecoveryCycles() != null
                            ? roadmap.getEstimatedRecoveryCycles()
                            : "Not available")
                            + ". Follow your recommended recovery roadmap.";

            notificationService.createNotificationIfNotExists(
                    profile,
                    title,
                    message,
                    NotificationType.RECOVERY_ROADMAP
            );
        }
    }

    private List<ExamAttempt> getLatestAttemptPerSubject(
            List<ExamAttempt> attempts) {

        Map<Long, ExamAttempt> latestBySubject = new HashMap<>();

        Comparator<ExamAttempt> order = Comparator
                .comparing(
                        ExamAttempt::getAttemptNumber,
                        Comparator.nullsFirst(Integer::compareTo)
                )
                .thenComparing(
                        ExamAttempt::getId,
                        Comparator.nullsFirst(Long::compareTo)
                );

        for (ExamAttempt attempt : attempts) {

            if (attempt == null
                    || attempt.getSubject() == null
                    || attempt.getSubject().getId() == null) {
                continue;
            }

            Long subjectId = attempt.getSubject().getId();
            ExamAttempt current = latestBySubject.get(subjectId);

            if (current == null || order.compare(attempt, current) > 0) {
                latestBySubject.put(subjectId, attempt);
            }
        }

        return new ArrayList<>(latestBySubject.values());
    }

    private AcademicReadinessResponse buildReadiness(
            Double passPercentage) {

        if (passPercentage == null) {

            return AcademicReadinessResponse.builder()
                    .readinessIndex(null)
                    .readinessLevel("NOT_ENOUGH_DATA")
                    .dataStatus("NOT_ENOUGH_DATA")
                    .explanation(
                            "Readiness cannot be assessed until examination outcomes are recorded. Your active backlogs are still included in your recovery plan."
                    )
                    .build();
        }

        String level = passPercentage >= 80
                ? "HIGH"
                : passPercentage >= 60
                ? "MODERATE"
                : "LOW";

        return AcademicReadinessResponse.builder()
                .readinessIndex(passPercentage)
                .readinessLevel(level)
                .dataStatus("AVAILABLE")
                .explanation(
                        "This indicator represents the percentage of latest recorded subject outcomes marked as passed. It is not a statistical prediction of future examination success."
                )
                .build();
    }
}
