package com.example.padelo.repositories;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.example.padelo.entities.Comments;

public interface CommentsRepository extends JpaRepository<Comments, Long> {

    List<Comments> findByPostId(Long postId);

    List<Comments> findByUserId(Long userId);

    @Query("SELECT c FROM Comments c WHERE c.postId = :postId AND c.userId = :userId")
    List<Comments> findByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);

}