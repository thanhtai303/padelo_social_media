package com.example.padelo.dtos;

import java.util.List;

import com.example.padelo.entities.User;

import lombok.Data;

@Data
public class GetListMatchSecretBio {
    private int id;
    private String nickName;
    private String aiAvatar;
    private int userId;
    private String aboutMe;
    private String hobbies;
    private String country;
    private String gender;
    private String race;
    private String skinColor;
    private Boolean tattoo = false;
    private int age;
    private String zodiac;
    private List<String> hobbiesList;
    private User user;
    private String chatRoomId;
    private boolean isOnline;
}
