package com.example.padelo.dtos;

import java.util.List;

import com.example.padelo.entities.Background;
import com.example.padelo.entities.Clothing;
import com.example.padelo.entities.EyeColor;
import com.example.padelo.entities.HairColor;
import com.example.padelo.entities.HairStyle;
import com.example.padelo.entities.Race;
import com.example.padelo.entities.SkinColor;
import com.example.padelo.entities.Style;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class AllBehaviourResponse {
    List<SkinColor> skinColors;
    List<EyeColor> eyeColors;
    List<HairStyle> hairStyles;
    List<HairColor> hairColors;
    List<Clothing> clothings;
    List<Background> backgrounds;
    List<Style> styles;
    List<Race> races;
}
