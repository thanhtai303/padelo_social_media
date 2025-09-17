package com.example.padelo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.padelo.entities.MatchSecretBio;
import com.example.padelo.entities.SecretBio;

@Repository
public interface MatchSecretBioRepository extends JpaRepository<MatchSecretBio, Integer> {

    boolean existsByChatRoomId(String chatRoomId);

    boolean existsBySenderAndReceiver(SecretBio sender, SecretBio receiver);

    Optional<MatchSecretBio> findBySenderAndReceiver(SecretBio sender, SecretBio receiver);

    List<MatchSecretBio> findBySender(SecretBio sender);

    @Query("SELECT count(m) FROM MatchSecretBio m WHERE (m.sender = :sender OR m.receiver = :sender) AND m.status = 'ACCEPTED'")
    long countMutualMatchesBySender(@Param("sender") SecretBio sender);

    @Modifying
    @Query("DELETE FROM MatchSecretBio m WHERE " +
            "(m.sender = :sender AND m.receiver = :receiver) OR " +
            "(m.sender = :receiver AND m.receiver = :sender)")
    void deleteMatchRecords(@Param("sender") SecretBio sender, @Param("receiver") SecretBio receiver);

    @Query(value = "SELECT s.* FROM secret_bio s " +
            "JOIN match_secret_bio m ON (m.sender_id = s.id OR m.receiver_id = s.id) " +
            "WHERE (m.sender_id = :senderId OR m.receiver_id = :senderId) " +
            "AND s.id <> :senderId AND m.status = 'ACCEPTED'", nativeQuery = true)
    List<SecretBio> findMutualMatchesBySender(@Param("senderId") int senderId);

    @Query("SELECT m FROM MatchSecretBio m WHERE m.sender.id = :senderId AND m.status = 'PENDING'")
    List<MatchSecretBio> findBySenderId(@Param("senderId") int senderId);

    @Query("SELECT m FROM MatchSecretBio m WHERE m.receiver.id = :receiverId AND m.status = 'PENDING'")
    List<MatchSecretBio> findByReceiverId(@Param("receiverId") int receiverId);

    @Query(value = "SELECT DISTINCT s.* FROM secret_bio s " +
            "JOIN match_secret_bio m1 ON (m1.sender_id = s.id OR m1.receiver_id = s.id) " +
            "JOIN match_secret_bio m2 ON (m2.sender_id = m1.sender_id OR m2.sender_id = m1.receiver_id OR " +
            "                            m2.receiver_id = m1.sender_id OR m2.receiver_id = m1.receiver_id) " +
            "WHERE (m2.sender_id = :senderId OR m2.receiver_id = :senderId) " +
            "AND m1.status = 'ACCEPTED' AND m2.status = 'ACCEPTED' " +
            "AND s.id <> :senderId " +
            "AND s.id NOT IN (SELECT s2.id FROM secret_bio s2 " +
            "                 JOIN match_secret_bio m3 ON (m3.sender_id = s2.id OR m3.receiver_id = s2.id) " +
            "                 WHERE (m3.sender_id = :senderId OR m3.receiver_id = :senderId) " +
            "                 AND m3.status = 'ACCEPTED')", nativeQuery = true)
    List<SecretBio> findMatchesOfMatchesExcludingSenderAndDirectMatches(@Param("senderId") int senderId);

}
