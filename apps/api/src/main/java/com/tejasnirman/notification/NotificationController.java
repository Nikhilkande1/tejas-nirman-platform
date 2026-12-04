package com.tejasnirman.notification;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<NotificationService.NotificationDto>> listMine(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(notificationService.listMine(user.userId()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID id
    ) {
        notificationService.markRead(user.userId(), id);
        return ApiResponse.ok(null);
    }
}
