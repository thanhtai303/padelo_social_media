package com.example.padelo.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.padelo.entities.SecretBio;

@Repository
public interface SecretBioRepository extends JpaRepository<SecretBio, Integer> {

    @Query("SELECT sb FROM SecretBio sb WHERE sb.userId = :userId")
    Optional<SecretBio> findByUserId(@Param("userId") int userId);

    @Query(value = """
            SELECT
                sb.id,
                sb.nick_name,
                sb.ai_avatar,
                sb.user_id,
                sb.about_me,
                sb.hobbies,
                sb.country,
                sb.gender,
                sb.race,
                sb.skin_color,
                sb.tattoo,
                sb.zodiac,
                sb.age
            FROM secret_bio sb
            LEFT JOIN match_secret_bio msb ON (msb.sender_id = :currentUserId AND msb.receiver_id = sb.id)
                                          OR (msb.receiver_id = :currentUserId AND msb.sender_id = sb.id)
            WHERE sb.user_id != :currentUserId
            AND msb.id IS NULL
            ORDER BY
                -- 1. Country match (same country first)
                (sb.country = :currentUserCountry) DESC,

                -- 2. Opposite gender match
                (CASE
                    WHEN :currentUserGender = 'male' AND sb.gender = 'female' THEN 1
                    WHEN :currentUserGender = 'female' AND sb.gender = 'male' THEN 1
                    WHEN :currentUserGender NOT IN ('male', 'female') AND sb.gender != :currentUserGender THEN 1
                    ELSE 0
                END) DESC,

                -- 3. Hobbies match (at least 1 common hobby)
                JSON_OVERLAPS(sb.hobbies, CAST(:currentUserHobbies AS JSON)) DESC,

                -- 4. Age difference (closest age within 5 years)
                (ABS(sb.age - :currentUserAge) <= 5) DESC,
                ABS(sb.age - :currentUserAge) ASC,

                -- 5. Race match
                (sb.race = :currentUserRace) DESC,

                -- 6. Skin color match
                (sb.skin_color = :currentUserSkinColor) DESC,

                -- 7. Zodiac match
                (sb.zodiac = :currentUserZodiac) DESC,

                -- 8. Tattoo match
                (sb.tattoo = :currentUserTattoo) DESC,

                -- 9. Final tie-breaker
                sb.id ASC
            """, nativeQuery = true)
    List<SecretBio> findAllMatchingSecretBios(
            @Param("currentUserId") int currentUserId,
            @Param("currentUserCountry") String currentUserCountry,
            @Param("currentUserGender") String currentUserGender,
            @Param("currentUserHobbies") String currentUserHobbies,
            @Param("currentUserAge") Integer currentUserAge,
            @Param("currentUserRace") String currentUserRace,
            @Param("currentUserSkinColor") String currentUserSkinColor,
            @Param("currentUserZodiac") String currentUserZodiac,
            @Param("currentUserTattoo") Boolean currentUserTattoo);
}
