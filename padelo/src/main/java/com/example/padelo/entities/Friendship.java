package com.example.padelo.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

import com.example.padelo.enums.FriendshipStatus;

@Data
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "friendships")
public class Friendship {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  User user;

  @ManyToOne
  @JoinColumn(name = "friend_id", nullable = false)
  User friend;

  Date createdAt;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  FriendshipStatus status;

  @PrePersist
  protected void onCreate() {
    createdAt = new Date();
  }
}