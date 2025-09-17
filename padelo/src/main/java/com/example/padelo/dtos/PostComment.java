package com.example.padelo.dtos;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PostComment {
    private Long id;
    private LocalDateTime timestamp;
    private Long postId;
    private int userId;
    private String content;
    private String userName;
    private String imageUrl;
    private String profilePicture;

    public PostComment() {
    }

}
