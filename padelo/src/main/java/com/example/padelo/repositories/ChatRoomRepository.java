package com.example.padelo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.padelo.entities.ChatRoom;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    @Query(value = "SELECT * FROM chat_room c WHERE (c.user_1 = :user1 AND c.user_2 = :user2) OR (c.user_1 = :user2 AND c.user_2 = :user1)", nativeQuery = true)
    ChatRoom findByUser1AndUser2(@Param("user1") int user1, @Param("user2") int user2);
}