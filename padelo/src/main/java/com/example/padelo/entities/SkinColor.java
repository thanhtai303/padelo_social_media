package com.example.padelo.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "skin_color")
@Data
@Getter
@Setter
public class SkinColor {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false)
  private String tone;

  @Column(name = "hex_code", nullable = false, length = 7)
  private String hexCode;

  @Column(nullable = false, length = 20)
  private String rgb;

}