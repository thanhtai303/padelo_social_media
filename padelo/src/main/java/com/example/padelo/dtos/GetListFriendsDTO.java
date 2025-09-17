package com.example.padelo.dtos;

import java.util.Date;

import com.example.padelo.entities.Behavior;
import com.example.padelo.entities.ChatRoom;

import lombok.Data;

@Data
public class GetListFriendsDTO {
    int id;
    String firstName;
    String lastName;
    String email;
    String password;
    String phoneNumber;
    String address;
    String role;
    String profilePicture;
    Date dateOfBirth;
    Date createdAt;
    boolean enabled;
    Behavior behavior;
    Date lastSeen;
    boolean online;
    String searchTerm;
    ChatRoom chatRoom;
}
