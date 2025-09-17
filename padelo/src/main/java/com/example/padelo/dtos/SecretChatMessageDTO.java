package com.example.padelo.dtos;

import lombok.Data;

@Data
public class SecretChatMessageDTO {
    private int senderId;
    private int receiverId;
    private String content;
    private String roomId;
}
