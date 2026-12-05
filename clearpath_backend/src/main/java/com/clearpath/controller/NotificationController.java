package com.clearpath.controller;

import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.NotificationResponse;
import com.clearpath.entity.Notification;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.User;
import com.clearpath.exception.AcademicProfileNotFoundException;
import com.clearpath.repository.StudentAcademicProfileRepository;
import com.clearpath.service.NotificationService;
import com.clearpath.service.StudentAcademicProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    private final StudentAcademicProfileService
            studentAcademicProfileService;

    private final StudentAcademicProfileRepository
            studentAcademicProfileRepository;

    @GetMapping
    public ApiResponse<List<NotificationResponse>> getStudentNotification() {

        User user = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        StudentAcademicProfile profile =
                studentAcademicProfileRepository
                        .findByUser(user)
                        .orElseThrow(AcademicProfileNotFoundException::new);

        List<NotificationResponse> notifications =
                notificationService.getStudentNotifications(profile);

        return ApiResponse.<List<NotificationResponse>>builder()
                .success(true)
                .message("Notifications fetched successfully")
                .data(notifications)
                .build();
    }

    @GetMapping("/unread")
    public ApiResponse<List<NotificationResponse>> getUnreadNotifications(){

        User user = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        StudentAcademicProfile profile =
                studentAcademicProfileRepository
                        .findByUser(user)
                        .orElseThrow(AcademicProfileNotFoundException::new);

        List<NotificationResponse> notifications =
                notificationService.getUnreadNotifications(profile);

        return ApiResponse.<List<NotificationResponse>>builder()
                .success(true)
                .message("Unread notifications fetched successfully")
                .data(notifications)
                .build();
    }

    @PatchMapping("/{notificationId}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long notificationId) {

        notificationService.markAsRead(notificationId);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Notification marked as read")
                .data(null)
                .build();
    }
}
