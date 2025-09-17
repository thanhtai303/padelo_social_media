package com.example.padelo.dtos;

import com.example.padelo.enums.ChatTypeEnum;
import lombok.Data;

@Data
public class ChatMessageDTO {
    private int senderId;
    private int receiverId;
    private String imgBase64;
    private String content;
    private String roomId;
    private ChatTypeEnum chatType;
}
