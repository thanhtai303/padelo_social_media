package com.example.padelo.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequestDto {
    private String target;
    private int senderId;
    private int receiverId;
    private String message;
    private long postId;

}
