package com.example.padelo.repositories;

import com.example.padelo.entities.Friendship;

import com.example.padelo.entities.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
        boolean existsByUserAndFriend(User user, User friend);

        Optional<Friendship> findByUserAndFriend(User user, User friend);

        List<Friendship> findByUser(User user);

        @Query("SELECT count(f) FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'")
        long countMutualFriendsByUser(@Param("user") User user);

        @Modifying
        @Query("DELETE FROM Friendship f WHERE " +
                        "(f.user = :user AND f.friend = :friend) OR " +
                        "(f.user = :friend AND f.friend = :user)")
        void deleteFriendshipRecords(@Param("user") User user, @Param("friend") User friend);

        @Query(value = "SELECT u.* FROM users u " +
                        "JOIN friendships f ON (f.user_id = u.id OR f.friend_id = u.id) " +
                        "WHERE (f.user_id = :userId OR f.friend_id = :userId) " +
                        "AND u.id <> :userId AND f.status = 'ACCEPTED'", nativeQuery = true)
        List<User> findMutualFriendsByUser(@Param("userId") int userId);

        @Query("SELECT f FROM Friendship f WHERE f.user.id = :userId AND f.status = 'PENDING'")
        List<Friendship> findByUserId(@Param("userId") int userId);

        @Query("SELECT f FROM Friendship f WHERE f.friend.id = :friendId AND f.status = 'PENDING'")
        List<Friendship> findByFriendId(@Param("friendId") int friendId);

        @Query(value = "SELECT DISTINCT u.* FROM users u " +
                        "JOIN friendships f1 ON (f1.user_id = u.id OR f1.friend_id = u.id) " +
                        "JOIN friendships f2 ON (f2.user_id = f1.user_id OR f2.user_id = f1.friend_id OR " +
                        "                       f2.friend_id = f1.user_id OR f2.friend_id = f1.friend_id) " +
                        "WHERE (f2.user_id = :userId OR f2.friend_id = :userId) " +
                        "AND f1.status = 'ACCEPTED' AND f2.status = 'ACCEPTED' " +
                        "AND u.id <> :userId " +
                        "AND u.id NOT IN (SELECT u2.id FROM users u2 " +
                        "                 JOIN friendships f3 ON (f3.user_id = u2.id OR f3.friend_id = u2.id) " +
                        "                 WHERE (f3.user_id = :userId OR f3.friend_id = :userId) " +
                        "                 AND f3.status = 'ACCEPTED')", nativeQuery = true)
        List<User> findFriendsOfFriendsExcludingUserAndDirectFriends(@Param("userId") int userId);

}