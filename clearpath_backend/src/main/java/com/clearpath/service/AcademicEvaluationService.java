package com.clearpath.service;

import org.springframework.stereotype.Service;

@Service
public class AcademicEvaluationService {

    private static final double PASSING_MARKS = 40.0;

    public double calculateTotalMarks(double internalMarks,
                                      double externalMarks) {

        return internalMarks + externalMarks;
    }

    public boolean hasPassed(double totalMarks) {

        return totalMarks >= PASSING_MARKS;
    }
}