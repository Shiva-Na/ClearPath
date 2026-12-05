
package com.clearpath.repository;

import com.clearpath.entity.Notification;
import com.clearpath.entity.NotificationType;
import com.clearpath.entity.StudentAcademicProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStudentAcademicProfileOrderByCreatedAtDesc(
            StudentAcademicProfile studentAcademicProfile
    );

    List<Notification> findByStudentAcademicProfileAndIsReadFalseOrderByCreatedAtDesc(
            StudentAcademicProfile studentAcademicProfile
    );

    boolean existsByStudentAcademicProfileAndTypeAndTitleAndMessage(
            StudentAcademicProfile studentAcademicProfile,
            NotificationType type,
            String title,
            String message
    );
}
