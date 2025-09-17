package com.example.padelo.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.*;

@Entity
@Table(name = "post")
public class Post {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "image_urls", columnDefinition = "JSON")
    private String imageUrl; // Stored as JSON string

    @Column(name = "timestamp")
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(name = "likes_count", columnDefinition = "INT DEFAULT 0")
    private Integer likesCount;

    @Column(name = "comments_count", columnDefinition = "INT DEFAULT 0")
    private Integer commentsCount;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "approved")
    private boolean approved = true;

    @Transient
    private List<String> imageUrlList; // For convenience, not stored in DB

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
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
        if (imageUrl == null || imageUrl.isEmpty()) {
            return new ArrayList<>();
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(imageUrl, new TypeReference<List<String>>() {
        });
    }

    public void setImageUrlList(List<String> urls) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        this.imageUrlList = urls;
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
