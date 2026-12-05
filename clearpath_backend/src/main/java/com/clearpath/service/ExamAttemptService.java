
package com.clearpath.service;

import com.clearpath.dto.request.CreateExamAttemptRequest;
import com.clearpath.dto.response.ExamAttemptResponse;
import com.clearpath.entity.ExamAttempt;
import com.clearpath.entity.NotificationType;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.Subject;
import com.clearpath.entity.User;
import com.clearpath.exception.AcademicProfileNotFoundException;
import com.clearpath.exception.SubjectNotFoundException;
import com.clearpath.repository.ExamAttemptRepository;
import com.clearpath.repository.StudentAcademicProfileRepository;
import com.clearpath.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final StudentAcademicProfileRepository studentAcademicProfileRepository;
    private final SubjectRepository subjectRepository;
    private final AcademicEvaluationService academicEvaluationService;
    private final BacklogService backlogService;
    private final NotificationService notificationService;

    public ExamAttemptResponse createExamAttempt(CreateExamAttemptRequest request) {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        StudentAcademicProfile profile = studentAcademicProfileRepository
                .findByUser(user)
                .orElseThrow(AcademicProfileNotFoundException::new);

        Subject subject = subjectRepository
                .findById(request.getSubjectId())
                .orElseThrow(SubjectNotFoundException::new);

        double totalMarks =
                academicEvaluationService.calculateTotalMarks(
                        request.getInternalMarks(),
                        request.getExternalMarks()
                );

        boolean passed =
                academicEvaluationService.hasPassed(totalMarks);

        ExamAttempt examAttempt = ExamAttempt.builder()
                .studentAcademicProfile(profile)
                .subject(subject)
                .attemptNumber(request.getAttemptNumber())
                .internalMarks(request.getInternalMarks())
                .externalMarks(request.getExternalMarks())
                .totalMarks(totalMarks)
                .passed(passed)
                .build();

        ExamAttempt savedAttempt = examAttemptRepository.save(examAttempt);

        backlogService.updateBacklogStatus(
                profile,
                subject,
                passed
        );

        String title = passed
                ? "Exam Attempt Passed"
                : "Exam Attempt Result Recorded";

        String message = passed
                ? "Congratulations! You passed "
                + subject.getSubjectName()
                + " with "
                + totalMarks
                + " marks."
                : "You did not pass "
                + subject.getSubjectName()
                + ". Your result is "
                + totalMarks
                + " marks. This subject has been added to your backlog recovery tracking.";

        notificationService.createNotification(
                profile,
                title,
                message,
                NotificationType.EXAM_ATTEMPT
        );

        return ExamAttemptResponse.builder()
                .id(savedAttempt.getId())
                .subjectCode(savedAttempt.getSubject().getSubjectCode())
                .attemptNumber(savedAttempt.getAttemptNumber())
                .totalMarks(savedAttempt.getTotalMarks())
                .passed(savedAttempt.getPassed())
                .build();
    }

    public List<ExamAttemptResponse> getStudentExamAttempts() {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        StudentAcademicProfile profile = studentAcademicProfileRepository
                .findByUser(user)
                .orElseThrow(AcademicProfileNotFoundException::new);

        return examAttemptRepository.findByStudentAcademicProfile(profile)
                .stream()
                .map(attempt -> ExamAttemptResponse.builder()
                        .id(attempt.getId())
                        .subjectCode(attempt.getSubject().getSubjectCode())
                        .attemptNumber(attempt.getAttemptNumber())
                        .totalMarks(attempt.getTotalMarks())
                        .passed(attempt.getPassed())
                        .build())
                .toList();
    }
}
