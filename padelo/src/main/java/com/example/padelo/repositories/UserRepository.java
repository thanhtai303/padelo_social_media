package com.example.padelo.repositories;

import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.padelo.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
  User findByEmail(String email);

  User findByPhoneNumber(String phoneNumber);

  User findByRole(String role);

  boolean existsByEmail(String email);

  boolean existsByPhoneNumber(String phoneNumber);

  List<User> findByIdIn(List<Integer> userIds);

  @Modifying
  @Query("UPDATE User u SET u.lastSeen = :lastSeen WHERE u.id = :userId")
  void updateLastSeen(@Param("userId") int userId, @Param("lastSeen") Date lastSeen);

  @Query("SELECT u FROM User u WHERE u.lastSeen >= :threshold")
  List<User> findOnlineUsers(@Param("threshold") Date threshold);

  @Query("SELECT COUNT(u) FROM User u WHERE u.enabled = true")
  long countByEnabledTrue();
}
