package com.example.padelo.entities;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "images")
@NoArgsConstructor
@AllArgsConstructor
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "field", length = 50)
    private String field;

    @Column(name = "urls")
    private String urls;

    @Column(name = "user_id")
    private Integer userId;

    @Transient
    private List<String> urlList;

    public List<String> getUrlList() {
        if (urls == null || urls.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(urls, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse image urls", e);
        }
    }

    public void setUrlList(List<String> urlList) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.urls = mapper.writeValueAsString(urlList);
            this.urlList = urlList;
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize image urls", e);
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getUrls() {
        return urls;
    }

    public void setUrls(String urls) {
        this.urls = urls;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

}
