package com.example.padelo.repositories;

import com.example.padelo.entities.Hobby;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HobbyRepository extends JpaRepository<Hobby, Long> {

}