package com.example.padelo.repositories;

import com.example.padelo.entities.Notifications;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notifications, Long> {
    Notifications findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    @Query(value = "SELECT * FROM notifications WHERE receiver_id = :receiverId")
    List<Notifications> findByReceiverId(int receiverId);

    @Query(value = "SELECT * FROM notifications WHERE receiver_id = :receiverId AND sender_id = :senderId AND type ='FRIEND_REQUEST'")
    Notifications findByReceiverIdAndSenderId(int receiverId, int senderId);
}