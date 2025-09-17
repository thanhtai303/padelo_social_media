package com.example.padelo.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "secret_message")
public class SecretMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", foreignKey = @ForeignKey(name = "fk_sender_to_secret_message"))
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
    private SecretBio sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", foreignKey = @ForeignKey(name = "fk_receiver_to_secret_message"))
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
    private SecretBio receiver;

    @Column(name = "room_id", length = 50)
    private String roomId;

    // Default constructor
    public SecretMessage() {
    }

    // Constructor with parameters
    public SecretMessage(String content, LocalDateTime sentAt, SecretBio sender, SecretBio receiver, String roomId) {
        this.content = content;
        this.sentAt = sentAt;
        this.sender = sender;
        this.receiver = receiver;
        this.roomId = roomId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public SecretBio getSender() {
        return sender;
    }

    public void setSender(SecretBio sender) {
        this.sender = sender;
    }

    public SecretBio getReceiver() {
        return receiver;
    }

    public void setReceiver(SecretBio receiver) {
        this.receiver = receiver;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    @Override
    public String toString() {
        return "SecretMessage{" +
                "id=" + id +
                ", content='" + content + '\'' +
                ", sentAt=" + sentAt +
                ", roomId='" + roomId + '\'' +
                '}';
    }
}
