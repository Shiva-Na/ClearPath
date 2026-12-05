
package com.clearpath.service;

import com.clearpath.dto.response.NotificationResponse;
import com.clearpath.entity.Notification;
import com.clearpath.entity.NotificationType;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.exception.NotificationNotFoundException;
import com.clearpath.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void createNotification(
            StudentAcademicProfile studentAcademicProfile,
            String title,
            String message,
            NotificationType type
    ) {
        Notification notification = Notification.builder()
                .studentAcademicProfile(studentAcademicProfile)
                .title(title)
                .message(message)
                .type(type)
                .build();

        notificationRepository.save(notification);
    }

    public void createNotificationIfNotExists(
            StudentAcademicProfile studentAcademicProfile,
            String title,
            String message,
            NotificationType type
    ) {
        boolean alreadyExists =
                notificationRepository
                        .existsByStudentAcademicProfileAndTypeAndTitleAndMessage(
                                studentAcademicProfile,
                                type,
                                title,
                                message
                        );

        if (!alreadyExists) {
            createNotification(
                    studentAcademicProfile,
                    title,
                    message,
                    type
            );
        }
    }

    public List<NotificationResponse> getStudentNotifications(
            StudentAcademicProfile studentAcademicProfile
    ) {
        List<Notification> notifications =
                notificationRepository
                        .findByStudentAcademicProfileOrderByCreatedAtDesc(
                                studentAcademicProfile
                        );

        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<NotificationResponse> getUnreadNotifications(
            StudentAcademicProfile studentAcademicProfile
    ) {
        List<Notification> notifications =
                notificationRepository
                        .findByStudentAcademicProfileAndIsReadFalseOrderByCreatedAtDesc(
                                studentAcademicProfile
                        );

        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void markAsRead(Long notificationId) {

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(NotificationNotFoundException::new);

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    private NotificationResponse mapToResponse(
            Notification notification
    ) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
