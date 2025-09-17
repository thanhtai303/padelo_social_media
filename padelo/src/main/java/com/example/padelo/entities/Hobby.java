package com.example.padelo.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "hobby")
@Getter
@Setter
public class Hobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "hobby", nullable = false)
    private String hobby;

    // Constructors
    public Hobby() {
    }

}