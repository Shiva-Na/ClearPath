
package com.clearpath.service;

import com.clearpath.dto.response.StudyAllocationResponse;
import com.clearpath.dto.response.WeakSubjectResponse;
import com.clearpath.entity.Backlog;
import com.clearpath.entity.StudyPriority;
import com.clearpath.entity.Subject;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyAllocationService {

    public List<StudyAllocationResponse> generateStudyPlan(
            List<WeakSubjectResponse> weakSubjects) {

        return generateStudyPlan(weakSubjects, List.of());
    }

    public List<StudyAllocationResponse> generateStudyPlan(
            List<WeakSubjectResponse> weakSubjects,
            List<Backlog> activeBacklogs) {

        Map<String, StudyAllocationResponse> plan =
                new LinkedHashMap<>();

        if (activeBacklogs != null) {
            for (Backlog backlog : activeBacklogs) {

                if (backlog == null
                        || !Boolean.TRUE.equals(backlog.getActive())
                        || backlog.getSubject() == null) {
                    continue;
                }

                Subject subject = backlog.getSubject();
                String name = subject.getSubjectName();

                if (name == null || name.isBlank()) {
                    continue;
                }

                int attempts = backlog.getTotalAttempts() == null
                        ? 0 : Math.max(0, backlog.getTotalAttempts());

                int credits = subject.getCredits() == null
                        ? 0 : Math.max(0, subject.getCredits());

                int ageDays = backlog.getBacklogCreatedDate() == null
                        ? 0
                        : (int) Math.max(0, ChronoUnit.DAYS.between(
                        backlog.getBacklogCreatedDate(),
                        LocalDate.now()
                ));

                int score = calculatePriorityScore(
                        attempts, credits, ageDays
                );

                StudyPriority priority = determinePriority(
                        Math.max(35, score)
                );

                String reason = buildBacklogReason(
                        attempts, credits, ageDays, priority
                );

                plan.put(name.toLowerCase(),
                        StudyAllocationResponse.builder()
                                .subjectName(name)
                                .recommendedHoursPerWeek(
                                        recommendedHours(priority))
                                .priority(priority.name())
                                .reason(reason)
                                .build());
            }
        }

        if (weakSubjects != null) {
            for (WeakSubjectResponse subject : weakSubjects) {

                if (subject == null
                        || subject.getSubjectName() == null
                        || subject.getSubjectName().isBlank()) {
                    continue;
                }

                String key = subject.getSubjectName().toLowerCase();

                if (plan.containsKey(key)) {
                    continue;
                }

                int attempts = subject.getAttempts() == null
                        ? 0 : subject.getAttempts();

                StudyPriority priority = attempts >= 3
                        ? StudyPriority.HIGH
                        : StudyPriority.MEDIUM;

                String reason = attempts >= 3
                        ? "Repeated examination attempts indicate that this subject needs focused revision and guided practice."
                        : "The latest recorded examination result indicates that this subject needs additional preparation.";

                plan.put(key,
                        StudyAllocationResponse.builder()
                                .subjectName(subject.getSubjectName())
                                .recommendedHoursPerWeek(
                                        recommendedHours(priority))
                                .priority(priority.name())
                                .reason(reason)
                                .build());
            }
        }

        List<StudyAllocationResponse> result =
                new ArrayList<>(plan.values());

        result.sort(Comparator
                .comparingInt((StudyAllocationResponse item) ->
                        getPriorityOrder(item.getPriority()))
                .thenComparing(
                        StudyAllocationResponse::getSubjectName,
                        Comparator.nullsLast(
                                String.CASE_INSENSITIVE_ORDER)
                ));

        return result;
    }

    private int recommendedHours(StudyPriority priority) {
        return switch (priority) {
            case HIGH -> 8;
            case MEDIUM -> 6;
            case LOW -> 4;
        };
    }

    private int calculatePriorityScore(
            int attempts, int credits, int ageDays) {

        int attemptScore = attempts >= 3 ? 40
                : attempts == 2 ? 25
                : attempts == 1 ? 10 : 0;

        int creditScore = credits >= 5 ? 30
                : credits >= 3 ? 20
                : credits > 0 ? 10 : 0;

        int ageScore = ageDays >= 365 ? 30
                : ageDays >= 180 ? 20
                : ageDays >= 90 ? 10 : 0;

        return Math.min(100,
                attemptScore + creditScore + ageScore);
    }

    private StudyPriority determinePriority(int score) {
        if (score >= 65) return StudyPriority.HIGH;
        if (score >= 35) return StudyPriority.MEDIUM;
        return StudyPriority.LOW;
    }

    private String buildBacklogReason(
            int attempts,
            int credits,
            int ageDays,
            StudyPriority priority) {

        List<String> reasons = new ArrayList<>();

        if (attempts >= 3) {
            reasons.add("Repeated attempts: " + attempts);
        } else if (attempts == 2) {
            reasons.add("Two recorded attempts");
        } else if (attempts == 1) {
            reasons.add("One recorded attempt");
        } else {
            reasons.add("Active backlog awaiting examination attempts");
        }

        if (credits >= 5) {
            reasons.add("High credit load: " + credits);
        } else if (credits >= 3) {
            reasons.add("Credit load: " + credits);
        }

        if (ageDays >= 365) {
            reasons.add("Backlog is at least one year old");
        } else if (ageDays >= 180) {
            reasons.add("Backlog is at least six months old");
        } else if (ageDays >= 90) {
            reasons.add("Backlog is at least three months old");
        }

        reasons.add("Recommended priority: " + priority.name());

        return String.join(". ", reasons) + ".";
    }

    private int getPriorityOrder(String priority) {
        if ("HIGH".equalsIgnoreCase(priority)) return 1;
        if ("MEDIUM".equalsIgnoreCase(priority)) return 2;
        return 3;
    }
}
