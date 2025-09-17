package com.example.padelo.dtos;

import com.example.padelo.entities.User;
import com.example.padelo.enums.FriendshipStatus;

import lombok.Data;

@Data
public class FriendshipDTO {
    private FriendshipStatus status;
    private User sender;
    private User receiver;
}
