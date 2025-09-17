package com.example.padelo.repositories;

import com.example.padelo.entities.HairColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HairColorRepository extends JpaRepository<HairColor, Integer> {
}
