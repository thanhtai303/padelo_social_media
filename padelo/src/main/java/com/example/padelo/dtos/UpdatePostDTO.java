package com.example.padelo.dtos;

import lombok.Data;

@Data
public class UpdatePostDTO {
    long postId;
    String content;
    java.util.List<String> oldImages;
}
