package com.example.padelo.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.padelo.entities.SecretBio;
import com.example.padelo.entities.SecretMessage;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecretMessageRepository extends JpaRepository<SecretMessage, Long> {

        // Find messages by room ID
        List<SecretMessage> findByRoomId(String roomId);

        // Find messages by room ID with pagination and ordering
        Page<SecretMessage> findByRoomIdOrderBySentAtDesc(String roomId, Pageable pageable);

        // Find messages by sender
        List<SecretMessage> findBySender(SecretBio sender);

        // Find messages by receiver
        List<SecretMessage> findByReceiver(SecretBio receiver);

        // Find messages between two users
        @Query("SELECT sm FROM SecretMessage sm WHERE " +
                        "(sm.sender = :user1 AND sm.receiver = :user2) OR " +
                        "(sm.sender = :user2 AND sm.receiver = :user1) " +
                        "ORDER BY sm.sentAt ASC")
        List<SecretMessage> findMessagesBetweenUsers(@Param("user1") SecretBio user1,
                        @Param("user2") SecretBio user2);

        // Find messages in a specific room between two users
        @Query("SELECT sm FROM SecretMessage sm WHERE " +
                        "sm.roomId = :roomId AND " +
                        "((sm.sender = :user1 AND sm.receiver = :user2) OR " +
                        "(sm.sender = :user2 AND sm.receiver = :user1)) " +
                        "ORDER BY sm.sentAt ASC")
        List<SecretMessage> findRoomMessagesBetweenUsers(@Param("roomId") String roomId,
                        @Param("user1") SecretBio user1,
                        @Param("user2") SecretBio user2);

        // Find messages sent after a specific time
        List<SecretMessage> findBySentAtAfter(LocalDateTime datetime);

        // Find messages in room sent after specific time
        List<SecretMessage> findByRoomIdAndSentAtAfterOrderBySentAtAsc(String roomId, LocalDateTime datetime);

        // Find recent messages by sender
        List<SecretMessage> findTop10BySenderOrderBySentAtDesc(SecretBio sender);

        // Find recent messages by receiver
        List<SecretMessage> findTop10ByReceiverOrderBySentAtDesc(SecretBio receiver);

        // Count messages in a room
        long countByRoomId(String roomId);

        // Count messages between two users
        @Query("SELECT COUNT(sm) FROM SecretMessage sm WHERE " +
                        "(sm.sender = :user1 AND sm.receiver = :user2) OR " +
                        "(sm.sender = :user2 AND sm.receiver = :user1)")
        long countMessagesBetweenUsers(@Param("user1") SecretBio user1,
                        @Param("user2") SecretBio user2);

        // Find messages containing specific content (case-insensitive)
        @Query("SELECT sm FROM SecretMessage sm WHERE " +
                        "LOWER(sm.content) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                        "ORDER BY sm.sentAt DESC")
        List<SecretMessage> findByContentContainingIgnoreCase(@Param("keyword") String keyword);

        // Find messages in a date range
        @Query("SELECT sm FROM SecretMessage sm WHERE " +
                        "sm.sentAt BETWEEN :startDate AND :endDate " +
                        "ORDER BY sm.sentAt DESC")
        List<SecretMessage> findMessagesByDateRange(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        // Delete messages older than specified date
        void deleteBySentAtBefore(LocalDateTime datetime);

        // Custom query to get conversation history with pagination
        @Query("SELECT sm FROM SecretMessage sm WHERE " +
                        "sm.roomId = :roomId " +
                        "ORDER BY sm.sentAt DESC")
        Page<SecretMessage> getConversationHistory(@Param("roomId") String roomId, Pageable pageable);
}
