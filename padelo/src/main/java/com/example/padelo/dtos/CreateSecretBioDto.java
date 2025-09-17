package com.example.padelo.dtos;

public class CreateSecretBioDto {

    private String nickName;

    private String aiAvatar;

    private String aboutMe;

    private String skinColor;

    private Boolean tatoo = false;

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

    public String getAboutMe() {
        return aboutMe;
    }

    public void setAboutMe(String aboutMe) {
        this.aboutMe = aboutMe;
    }

    public String getSkinColor() {
        return skinColor;
    }

    public void setSkinColor(String skinColor) {
        this.skinColor = skinColor;
    }

    public Boolean getTatoo() {
        return tatoo;
    }

    public void setTatoo(Boolean tatoo) {
        this.tatoo = tatoo;
    }
}
