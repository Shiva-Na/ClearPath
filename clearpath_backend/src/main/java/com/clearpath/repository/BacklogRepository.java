package com.clearpath.repository;

import com.clearpath.entity.Backlog;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BacklogRepository extends JpaRepository<Backlog, Long> {

    List<Backlog> findByStudentAcademicProfile(
            StudentAcademicProfile studentAcademicProfile);

    List<Backlog> findByStudentAcademicProfileAndActive(
            StudentAcademicProfile studentAcademicProfile,
            Boolean active);

    Optional<Backlog> findByStudentAcademicProfileAndSubject(
            StudentAcademicProfile studentAcademicProfile,
            Subject subject);

    List<Backlog> findByActive(Boolean active);
}