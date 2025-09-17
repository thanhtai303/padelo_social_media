package com.example.padelo.services;

import com.example.padelo.dtos.NotificationRequestDto;
import com.example.padelo.entities.Notifications;
import com.example.padelo.enums.NotificationStatus;
import com.example.padelo.enums.NotificationType;
import com.example.padelo.repositories.NotificationRepository;
import com.example.padelo.repositories.SecretBioRepository;
import com.example.padelo.repositories.UserRepository;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    private SecretBioRepository secretBioRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);
    private final FirebaseMessaging firebaseMessaging;

    public NotificationService(FirebaseMessaging firebaseMessaging) {
        this.firebaseMessaging = firebaseMessaging;
    }

    public List<Notifications> getNotifications() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        var data = notificationRepository.findByReceiverId(user.getId());
        data.sort((Notifications n1, Notifications n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()));
        return data;
    }

    public String sendFriendRequestNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();

        if (senderData == null) {
            LOGGER.error("Sender not found with ID: {}", request.getSenderId());
            return "Sender not found";
        }

        Notification notification = Notification.builder()
                .setTitle("New Friend Request")
                .setBody(senderData.getFirstName() + " " + senderData.getLastName()
                        + " sent you a friend request!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", senderData.getFirstName() + " " + senderData.getLastName())
                .putData("senderAvatar", senderData.getProfilePicture())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.FRIEND_REQUEST.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName() + " " + senderData.getLastName());
            notifications.setSenderAvatar(senderData.getProfilePicture());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public String acceptFriendRequestNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();
        Notification notification = Notification.builder()
                .setTitle("Friend Request Accepted")
                .setBody(senderData.getFirstName() + " " + senderData.getLastName()
                        + " has accepted your friend request!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", senderData.getFirstName() + " " + senderData.getLastName())
                .putData("senderAvatar", senderData.getProfilePicture())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.FRIEND_REQUEST_ACCEPTED.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName() + " " + senderData.getLastName());
            notifications.setSenderAvatar(senderData.getProfilePicture());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public String approvePostNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();

        Notification notification = Notification.builder()
                .setTitle("Post Approved")
                .setBody("Admin has approved your post!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", "Admin")
                .putData("senderAvatar", senderData.getProfilePicture())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.POST_APPROVED.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName());
            notifications.setSenderAvatar(senderData.getProfilePicture());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public String reviewPostNotification(NotificationRequestDto request) {
        // Validate input
        if (request == null || request.getTarget() == null
                || request.getTarget().isEmpty()) {
            LOGGER.error("Invalid request: senderId or target token is null or empty");
            throw new IllegalArgumentException("Sender ID and target token must not be null or empty");
        }

        // Fetch sender
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.orElseThrow(() -> {
            LOGGER.error("Sender not found for ID: {}", request.getSenderId());
            return new IllegalArgumentException("Sender not found for ID: " + request.getSenderId());
        });

        // Build notification
        Notification notification = Notification.builder()
                .setTitle("Post Under Review")
                .setBody("Admin is reviewing your post!")
                .build();

        // Build message
        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", "Admin")
                .putData("senderAvatar", senderData.getProfilePicture() != null ? senderData.getProfilePicture() : "")
                .putData("message", request.getMessage() != null ? request.getMessage() : "")
                .build();

        try {
            // Send notification
            String response = firebaseMessaging.send(message);

            // Save notification to database
            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.POST_REVIEWED.name());
            notifications.setMessage(request.getMessage() != null ? request.getMessage() : "");
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName() != null ? senderData.getFirstName() : "");
            notifications.setSenderAvatar(senderData.getProfilePicture() != null ? senderData.getProfilePicture() : "");

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage(), e);
            throw new RuntimeException("Error sending notification: " + e.getMessage(), e);
        }
    }

    public String commentPostNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();

        Notification notification = Notification.builder()
                .setTitle("New Comment on Your Post")
                .setBody("" + senderData.getFirstName() + " " + senderData.getLastName()
                        + " commented on your post!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", senderData.getFirstName() + " " + senderData.getLastName())
                .putData("senderAvatar", senderData.getProfilePicture())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.COMMENT_RECEIVED.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName());
            notifications.setSenderAvatar(senderData.getProfilePicture());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public String likedPostNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();

        Notification notification = Notification.builder()
                .setTitle("Post Liked")
                .setBody("" + senderData.getFirstName() + " " + senderData.getLastName()
                        + " liked on your post!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(senderData.getId()))
                .putData("senderName", senderData.getFirstName() + " " + senderData.getLastName())
                .putData("senderAvatar", senderData.getProfilePicture())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(request.getSenderId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.POST_LIKED.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(senderData.getFirstName());
            notifications.setSenderAvatar(senderData.getProfilePicture());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public Notifications handleReadNotification(long notificationId, String status) {
        Notifications notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        if (notification.getStatus().equals(NotificationStatus.SENT.name())) {
            switch (status) {
                case "READ":
                    notification.setStatus(NotificationStatus.READ.name());
                    break;
                case "ACCEPTED":
                    notification.setStatus(NotificationStatus.ACCEPTED.name());
                    break;
                case "REJECTED":
                    notification.setStatus(NotificationStatus.REJECTED.name());
                    break;
                case "DELETED":
                    notification.setStatus(NotificationStatus.DELETED.name());
                    break;
                default:
                    notification.setStatus(NotificationStatus.SENT.name());
            }

            LOGGER.info("Notification status updated to: {}", notification.getStatus());
            return notificationRepository.save(notification);

        } else {
            LOGGER.warn("Notification already processed with status: {}", notification.getStatus());
            return notification;
        }

    }

    public String sendMatchRequestNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();

        if (senderData == null) {
            LOGGER.error("Sender not found with ID: {}", request.getSenderId());
            return "Sender not found";
        }

        var secretBio = secretBioRepository.findByUserId(senderData.getId()).get();

        Notification notification = Notification.builder()
                .setTitle("New Match Secret Profile Request")
                .setBody(secretBio.getNickName() + " "
                        + " sent you a match secret profile request!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(secretBio.getId()))
                .putData("senderName", secretBio.getNickName())
                .putData("senderAvatar", secretBio.getAiAvatar())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(secretBio.getId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.MATCH_SECRET_BIO_REQUEST.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(secretBio.getNickName());
            notifications.setSenderAvatar(secretBio.getAiAvatar());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }

    public String acceptMatchRequestNotification(NotificationRequestDto request) {
        var sender = userRepository.findById(request.getSenderId());
        var senderData = sender.get();
        var secretBio = secretBioRepository.findByUserId(senderData.getId()).get();
        Notification notification = Notification.builder()
                .setTitle("Match Secret Profile Request Accepted")
                .setBody(senderData.getFirstName() + " " + senderData.getLastName()
                        + " has accepted your match secret profile request!")
                .build();

        Message message = Message.builder()
                .setToken(request.getTarget())
                .setNotification(notification)
                .putData("senderId", String.valueOf(secretBio.getId()))
                .putData("senderName", secretBio.getNickName())
                .putData("senderAvatar", secretBio.getAiAvatar())
                .putData("message", request.getMessage())
                .build();

        try {
            String response = firebaseMessaging.send(message);

            Notifications notifications = new Notifications();
            notifications.setSenderId(secretBio.getId());
            notifications.setReceiverId(request.getReceiverId());
            notifications.setType(NotificationType.MATCH_SECRET_BIO_ACCEPTED.name());
            notifications.setMessage(request.getMessage());
            notifications.setStatus(NotificationStatus.SENT.name());
            notifications.setCreatedAt(java.time.LocalDateTime.now());
            notifications.setSenderName(secretBio.getNickName());
            notifications.setSenderAvatar(secretBio.getAiAvatar());

            notificationRepository.save(notifications);
            LOGGER.info("Notification sent successfully: {}", response);
            return response;
        } catch (Exception e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
            return "Error sending notification: " + e.getMessage();
        }
    }
}
