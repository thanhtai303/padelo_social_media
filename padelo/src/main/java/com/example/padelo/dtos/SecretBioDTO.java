package com.example.padelo.dtos;

import com.example.padelo.entities.SecretBio;
import com.example.padelo.enums.FriendshipStatus;

import lombok.Data;

@Data
public class SecretBioDTO {
    private FriendshipStatus status;
    private SecretBio sender;
    private SecretBio receiver;
}
