package com.example.padelo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.padelo.entities.Image;

@Repository
public interface ImageRepository extends JpaRepository<Image, Integer> {

    Optional<Image> findByFieldAndUserId(String field, Integer userId);

}
