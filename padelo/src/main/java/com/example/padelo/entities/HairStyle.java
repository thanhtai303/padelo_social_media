package com.example.padelo.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "hair_style")
public class HairStyle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "hair_style_name", nullable = false, length = 100)
    private String hairStyleName;

    @Column(name = "hair_img_url", length = 255)
    private String hairImgUrl;

    @Column(name = "hair_describe", length = 1000)
    private String hairDescribe;

    @Column(nullable = false, length = 255)
    private String category;

    @Column(nullable = false, length = 20)
    private String gender;
}
