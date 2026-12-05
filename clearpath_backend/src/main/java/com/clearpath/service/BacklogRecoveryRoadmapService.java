
package com.clearpath.service;

import com.clearpath.dto.response.BacklogPriorityResponse;
import com.clearpath.dto.response.RecoveryRoadmapResponse;
import com.clearpath.entity.Backlog;
import com.clearpath.entity.RecoveryDifficulty;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class BacklogRecoveryRoadmapService {

    public RecoveryRoadmapResponse generateRoadmap(
            List<Backlog> activeBacklogs) {

        if (activeBacklogs == null || activeBacklogs.isEmpty()) {
            return null;
        }

        List<BacklogPriorityResponse> priorities =
                new ArrayList<>();

        int totalCredits = 0;
        int scoreTotal = 0;
        int estimatedWeeklyHours = 0;

        for (Backlog backlog : activeBacklogs) {

            if (backlog == null
                    || !Boolean.TRUE.equals(backlog.getActive())
                    || backlog.getSubject() == null) {
                continue;
            }

            int attempts = backlog.getTotalAttempts() == null
                    ? 0 : Math.max(0, backlog.getTotalAttempts());

            int credits = backlog.getSubject().getCredits() == null
                    ? 0 : Math.max(0, backlog.getSubject().getCredits());

            int ageDays = backlog.getBacklogCreatedDate() == null
                    ? 0
                    : (int) Math.max(0, ChronoUnit.DAYS.between(
                    backlog.getBacklogCreatedDate(),
                    LocalDate.now()
            ));

            int score = calculatePriorityScore(
                    attempts, credits, ageDays
            );

            int planningScore = Math.max(35, score);

            String priority = planningScore >= 70
                    ? "HIGH" : "MEDIUM";

            List<String> reasons = new ArrayList<>();

            if (attempts >= 3) {
                reasons.add("Repeated attempts: " + attempts);
            } else if (attempts == 2) {
                reasons.add("Second recorded attempt");
            }

            if (credits >= 5) {
                reasons.add("High credit load: " + credits + " credits");
            } else if (credits >= 3) {
                reasons.add("Subject carries " + credits + " credits");
            }

            if (ageDays >= 365) {
                reasons.add("Backlog is at least one year old");
            } else if (ageDays >= 180) {
                reasons.add("Backlog is at least six months old");
            }

            if (reasons.isEmpty()) {
                reasons.add(
                        "Priority uses the available attempt, credit and age information"
                );
            }

            priorities.add(BacklogPriorityResponse.builder()
                    .subjectId(backlog.getSubject().getId())
                    .subjectCode(backlog.getSubject().getSubjectCode())
                    .subjectName(backlog.getSubject().getSubjectName())
                    .semester(backlog.getSubject().getSemester())
                    .credits(credits)
                    .totalAttempts(attempts)
                    .backlogAgeDays(ageDays)
                    .priorityScore(score)
                    .priority(priority)
                    .reason(String.join("; ", reasons))
                    .build());

            totalCredits += credits;
            scoreTotal += score;

            estimatedWeeklyHours += "HIGH".equals(priority) ? 8 : 6;
        }

        if (priorities.isEmpty()) {
            return null;
        }

        priorities.sort(Comparator.comparing(
                BacklogPriorityResponse::getPriorityScore,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        int count = priorities.size();
        int perCycle = Math.min(2, count);
        int cycles = (int) Math.ceil((double) count / perCycle);

        double averageScore = (double) scoreTotal / count;

        RecoveryDifficulty difficulty =
                count <= 2 && averageScore < 45
                        ? RecoveryDifficulty.EASY
                        : count <= 4 && averageScore < 65
                        ? RecoveryDifficulty.MODERATE
                        : count <= 6
                        ? RecoveryDifficulty.DIFFICULT
                        : RecoveryDifficulty.VERY_DIFFICULT;

        return RecoveryRoadmapResponse.builder()
                .totalActiveBacklogs(count)
                .totalBacklogCredits(totalCredits)
                .estimatedRecoveryCycles(cycles)
                .recommendedSubjectsPerCycle(perCycle)
                .prioritizedSubjects(priorities)
                .assumptions(List.of(
                        "A recovery cycle is a planning unit, not an official university semester.",
                        "The estimate plans for up to two backlog subjects per cycle; actual timing depends on university examination schedules.",
                        "Priority score is a transparent rule-based indicator using attempts (maximum 40 points), credits (maximum 30 points), and age (maximum 30 points).",
                        "The score is a planning aid, not a prediction of whether a subject will be cleared.",
                        "Weekly hours are a planning estimate: HIGH priority 8 hours, MEDIUM 6 hours, LOW 4 hours per subject. Adjust them to the student's actual availability."
                ))
                .dataStatus("AVAILABLE")
                .estimatedSemesters(null)
                .recommendedSubjectsPerSemester(null)
                .targetStudyHoursPerWeek(estimatedWeeklyHours)
                .recoveryDifficulty(difficulty)
                .strategy(
                        "Begin with the highest-priority subjects listed above. Review the plan after each examination result and update cleared or newly active backlogs."
                )
                .build();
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
}
