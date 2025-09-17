package com.example.padelo.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.NotificationService;

@RestController
@RequestMapping("/data/notification")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/get-notifications")
    public ResponseEntity<ResponseObject> getNotifications() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get notifications success",
                notificationService.getNotifications()));
    }

    @PutMapping("/update-notification-status")
    public ResponseEntity<ResponseObject> updateNotificationStatus(@RequestParam long notificationId,
            @RequestParam String status) {
        return ResponseEntity.ok(
                new ResponseObject("success", "200", null, "Update notification status success",
                        notificationService.handleReadNotification(notificationId, status)));
    }
}
