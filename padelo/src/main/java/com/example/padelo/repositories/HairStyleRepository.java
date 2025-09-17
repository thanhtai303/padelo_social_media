package com.example.padelo.repositories;

import com.example.padelo.entities.HairStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HairStyleRepository extends JpaRepository<HairStyle, Integer> {
}
