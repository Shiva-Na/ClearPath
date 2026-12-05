package com.clearpath.repository;

import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentAcademicProfileRepository
        extends JpaRepository<StudentAcademicProfile, Long> {

    Optional<StudentAcademicProfile> findByUser(User user);

    boolean existsByUser(User user);
}
