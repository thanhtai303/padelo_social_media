package com.example.padelo.repositories;

import com.example.padelo.entities.Message;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    @Query("SELECT * FROM messages WHERE chat_room_id = :chatRoomId ORDER BY sent_at ASC")
    List<Message> findByChatRoomId(Long chatRoomId);
}