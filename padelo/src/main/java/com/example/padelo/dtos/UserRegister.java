package com.example.padelo.dtos;

import java.util.Date;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegister {
  private String firstName;
  private String lastName;
  private String email;
  private String password;
  private String phoneNumber;
  private String address;
  private String profilePicture;
  private Date dateOfBirth;
  private String notificationToken;
  private List<String> hobbies;
  private String country;
  private String race;
  private String gender;
}
