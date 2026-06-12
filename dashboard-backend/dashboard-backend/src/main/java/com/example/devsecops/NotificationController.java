package com.example.devsecops;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public void sendNotification(@RequestParam String message) {

        notificationService.sendGlobalNotification(
                "DevSecOps",
                message,
                "info"
        );
    }
}