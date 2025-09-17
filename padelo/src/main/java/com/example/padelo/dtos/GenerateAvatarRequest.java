package com.example.padelo.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GenerateAvatarRequest {
    int age;
    String gender;
    String skinColor;
    String eyeColor;
    String hairStyle;
    String hairColor;
    String clothingType;
    String background;
    String imageStyle;
    String race;

}
