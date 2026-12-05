package com.clearpath.repository;

import com.clearpath.entity.ExamAttempt;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByStudentAcademicProfile(
            StudentAcademicProfile studentAcademicProfile);

    List<ExamAttempt> findBySubject(Subject subject);

    List<ExamAttempt> findByStudentAcademicProfileAndSubject(
            StudentAcademicProfile studentAcademicProfile,
            Subject subject);

    long countByStudentAcademicProfileAndSubject(
            StudentAcademicProfile studentAcademicProfile,
            Subject subject);
}