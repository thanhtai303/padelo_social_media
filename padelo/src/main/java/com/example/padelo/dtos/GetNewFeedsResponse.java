package com.example.padelo.dtos;

import java.time.LocalDateTime;
import java.util.List;

import com.example.padelo.entities.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GetNewFeedsResponse {

    private long id;

    private String content;

    private String imageUrl; // Stored as JSON string

    private LocalDateTime timestamp = LocalDateTime.now();

    private Integer likesCount;

    private Integer commentsCount;

    private int userId;

    private User user;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<String> getImageUrlList() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(imageUrl, new TypeReference<List<String>>() {
        });
    }

    public void setImageUrlList(List<String> urls) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        this.imageUrl = mapper.writeValueAsString(urls);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(Integer likesCount) {
        this.likesCount = likesCount;
    }

    public Integer getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(Integer commentsCount) {
        this.commentsCount = commentsCount;
    }
}
