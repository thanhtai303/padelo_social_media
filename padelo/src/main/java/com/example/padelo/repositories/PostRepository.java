package com.example.padelo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;

import com.example.padelo.entities.Post;

public interface PostRepository extends JpaRepository<Post, String> {
    @NativeQuery(value = "SELECT * FROM post WHERE user_id IN :userIds and approved = 1")
    List<Post> findByUserId(List<Integer> userIds);

    @NativeQuery(value = "SELECT * FROM post WHERE user_id = :userId")
    List<Post> findByUserId(int userId);

}
