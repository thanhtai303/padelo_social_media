package com.example.padelo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.padelo.entities.Likes;

public interface LikesRepository extends JpaRepository<Likes, Long> {

    List<Likes> findByPostId(Long postId);
}
