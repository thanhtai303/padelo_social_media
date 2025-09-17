package com.example.padelo.repositories;

import com.example.padelo.entities.Background;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BackgroundRepository extends JpaRepository<Background, Integer> {
}
