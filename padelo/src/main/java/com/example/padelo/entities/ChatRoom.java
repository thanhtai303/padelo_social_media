package com.example.padelo.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_room")
public class ChatRoom {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_1", nullable = false)
    private int user1;
    @Column(name = "user_2", nullable = false)
    private int user2;

    public ChatRoom() {
    }

    public ChatRoom(int user1, int user2) {
        this.user1 = user1;
        this.user2 = user2;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getUser1() {
        return user1;
    }

    public void setUser1(int user1) {
        this.user1 = user1;
    }

    public int getUser2() {
        return user2;
    }

    public void setUser2(int user2) {
        this.user2 = user2;
    }

    // Optional: toString for easy debugging
    @Override
    public String toString() {
        return "ChatRoom{" +
                "id=" + id +
                ", user1=" + user1 +
                ", user2=" + user2 +
                '}';
    }
}