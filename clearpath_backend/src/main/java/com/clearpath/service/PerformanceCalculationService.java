
package com.clearpath.service;

import com.clearpath.entity.PerformanceCategory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PerformanceCalculationService {

    public double calculateAverageMarks(List<Double> marks) {

        if (marks == null || marks.isEmpty()) {
            return 0.0;
        }

        return marks.stream()
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    public double calculatePassPercentage(
            int totalSubjects,
            int passedSubjects) {

        if (totalSubjects <= 0) {
            return 0.0;
        }

        return Math.round(
                ((double) passedSubjects / totalSubjects) * 10000.0
        ) / 100.0;
    }

    public int calculateGradePoint(double totalMarks) {

        if (totalMarks >= 90) return 10;
        if (totalMarks >= 80) return 9;
        if (totalMarks >= 70) return 8;
        if (totalMarks >= 60) return 7;
        if (totalMarks >= 50) return 6;
        if (totalMarks >= 40) return 5;

        return 0;
    }

    public double calculateSGPA(
            List<Integer> gradePoints,
            List<Integer> credits) {

        if (gradePoints == null || credits == null ||
                gradePoints.isEmpty() || credits.isEmpty()) {
            return 0.0;
        }

        if (gradePoints.size() != credits.size()) {
            throw new IllegalArgumentException(
                    "Grade points and credits must have the same size."
            );
        }

        int totalCredits = 0;
        int weightedGradePoints = 0;

        for (int i = 0; i < gradePoints.size(); i++) {

            if (gradePoints.get(i) == null || credits.get(i) == null) {
                continue;
            }

            if (credits.get(i) < 0) {
                throw new IllegalArgumentException(
                        "Credits cannot be negative."
                );
            }

            weightedGradePoints +=
                    gradePoints.get(i) * credits.get(i);

            totalCredits += credits.get(i);
        }

        if (totalCredits == 0) {
            return 0.0;
        }

        return (double) weightedGradePoints / totalCredits;
    }

    public double calculateCGPA(List<Double> sgpas) {

        if (sgpas == null || sgpas.isEmpty()) {
            return 0.0;
        }

        return sgpas.stream()
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    public double calculateAcademicPerformanceIndex(
            double cgpa,
            double passPercentage,
            int activeBacklogs) {

        double normalizedCgpa =
                Math.max(0.0, Math.min(cgpa, 10.0)) * 10.0;

        double normalizedPassPercentage =
                Math.max(0.0, Math.min(passPercentage, 100.0));

        double performanceIndex =
                (normalizedCgpa * 0.50) +
                        (normalizedPassPercentage * 0.50);

        return Math.round(performanceIndex * 100.0) / 100.0;
    }

    public PerformanceCategory classifyPerformance(
            double performanceIndex) {

        if (performanceIndex >= 85) {
            return PerformanceCategory.EXCELLENT;
        }

        if (performanceIndex >= 70) {
            return PerformanceCategory.GOOD;
        }

        if (performanceIndex >= 55) {
            return PerformanceCategory.AVERAGE;
        }

        if (performanceIndex >= 40) {
            return PerformanceCategory.AT_RISK;
        }

        return PerformanceCategory.CRITICAL;
    }
}
