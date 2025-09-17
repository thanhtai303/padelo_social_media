package com.example.padelo.entities;

import com.example.padelo.enums.FriendshipStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "match_secret_bio")
public class MatchSecretBio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "sender_id", referencedColumnName = "id")
    private SecretBio sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", referencedColumnName = "id")
    private SecretBio receiver;

    @Column(name = "status", length = 50)
    @Enumerated(EnumType.STRING)
    private FriendshipStatus status;

    @Column(name = "chat_room_id", length = 255, unique = true)
    private String chatRoomId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public FriendshipStatus getStatus() {
        return status;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }

    public String getChatRoomId() {
        return chatRoomId;
    }

    public void setChatRoomId(String chatRoomId) {
        this.chatRoomId = chatRoomId;
    }
}