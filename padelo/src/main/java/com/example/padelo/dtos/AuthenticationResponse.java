package com.example.padelo.dtos;

import java.util.List;

import com.example.padelo.entities.Notifications;
import com.example.padelo.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
  boolean authenticated;
  String token;
  User user;
  List<Notifications> notifications;
}
