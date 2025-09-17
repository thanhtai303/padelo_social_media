package com.example.padelo.entities;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.*;

@Entity
@Table(name = "secret_bio")
public class SecretBio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nick_name", nullable = false, length = 50)
    private String nickName;

    @Column(name = "ai_avatar", length = 255)
    private String aiAvatar;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "about_me", columnDefinition = "TEXT")
    private String aboutMe;

    @Column(name = "hobbies", columnDefinition = "TEXT")
    private String hobbies;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "gender", length = 50)
    private String gender;

    @Column(name = "race", length = 50)
    private String race;

    @Column(name = "skin_color", length = 50)
    private String skinColor;

    @Column(name = "tattoo", nullable = false)
    private Boolean tattoo = false;

    @Column(name = "age")
    private int age;

    @Column(name = "zodiac")
    private String zodiac;

    @Transient
    private List<String> hobbiesList;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User user;

    public List<String> getHobbiesList() {
        if (hobbies == null || hobbies.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(hobbies, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse hobbies", e);
        }
    }

    public void setHobbiesList(List<String> hobbiesList) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.hobbies = mapper.writeValueAsString(hobbiesList);
            this.hobbiesList = hobbiesList;
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize hobbies", e);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getAiAvatar() {
        return aiAvatar;
    }

    public void setAiAvatar(String aiAvatar) {
        this.aiAvatar = aiAvatar;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAboutMe() {
        return aboutMe;
    }

    public void setAboutMe(String aboutMe) {
        this.aboutMe = aboutMe;
    }

    public String getHobbies() {
        return hobbies;
    }

    public void setHobbies(String hobbies) {
        this.hobbies = hobbies;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRace() {
        return race;
    }

    public void setRace(String race) {
        this.race = race;
    }

    public String getSkinColor() {
        return skinColor;
    }

    public void setSkinColor(String skinColor) {
        this.skinColor = skinColor;
    }

    public Boolean getTattoo() {
        return tattoo;
    }

    public void setTattoo(Boolean tattoo) {
        this.tattoo = tattoo;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getZodiac() {
        return zodiac;
    }

    public void setZodiac(String zodiac) {
        this.zodiac = zodiac;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

}
