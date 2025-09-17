package com.example.padelo.repositories;

import com.example.padelo.entities.EyeColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EyeColorRepository extends JpaRepository<EyeColor, Integer> {
}
