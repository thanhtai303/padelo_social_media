package com.example.padelo.controllers;

import java.io.IOException;
import java.text.ParseException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.padelo.dtos.ResetPasswordRequest;
import com.example.padelo.dtos.EmailRequest;
import com.example.padelo.dtos.IntrospectRequest;
import com.example.padelo.dtos.LoginRequest;
import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.dtos.UpdateHobbiesDTO;
import com.example.padelo.dtos.UpdatePasswordDTO;
import com.example.padelo.dtos.UserRegister;
import com.example.padelo.entities.User;
import com.example.padelo.services.GoogleCloudApiService;
import com.example.padelo.services.UserService;
import com.nimbusds.jose.JOSEException;

@RestController
@RequestMapping("/data/user")
public class UserController {

  @Autowired
  private UserService userService;

  @Autowired
  private GoogleCloudApiService googleCloudApiService;

  @PostMapping(value = "/register")
  public ResponseEntity<ResponseObject> createUser(
      @RequestPart("newUser") UserRegister newUser,
      @RequestPart(value = "avatarImage", required = false) MultipartFile avatarImage) throws IOException {
    User createdUser = userService.createUser(newUser, avatarImage);
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "User registered successfully", createdUser));
  }

  @GetMapping("/get")
  public ResponseEntity<ResponseObject> getAllUsers() {

    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "Users retrieved successfully", userService.getAllUsersUser()));

  }

  @PostMapping("/login")
  public ResponseEntity<ResponseObject> loginUser(@RequestBody LoginRequest request) {
    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "User logged in successfully", userService.login(request)));
  }

  @PostMapping("/introspect")
  public ResponseEntity<ResponseObject> introspectUser(@RequestBody IntrospectRequest request)
      throws JOSEException, ParseException {
    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "Token introspected successfully",
            userService.introspect(request.getToken())));
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<ResponseObject> resetPassword(@RequestBody EmailRequest emailRequest) {
    return ResponseEntity.ok(userService.resetPassword(emailRequest.getEmail()));
  }

  @PostMapping("/reset-password")
  public ResponseEntity<ResponseObject> completeResetPassword(@RequestBody ResetPasswordRequest request) {
    return ResponseEntity.ok(userService.completeResetPassword(request.getToken(), request.getNewPassword()));
  }

  @PostMapping("/confirm")
  public ResponseEntity<ResponseObject> confirmAccount(@RequestParam String token) {
    return ResponseEntity.ok(userService.confirmAccount(token));
  }

  @GetMapping("/search")
  public ResponseEntity<ResponseObject> searchUser(@RequestParam String keyword) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "User search successful",
        userService.searchUsers(keyword)));
  }

  @GetMapping("/view-profile")
  public ResponseEntity<ResponseObject> viewProfile(@RequestParam int userId) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "User profile retrieved successfully",
        userService.getUserProfile(userId)));
  }

  @GetMapping("/get-all-behavior")
  public ResponseEntity<ResponseObject> getAllBehavior() {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "All behavior retrieved successfully",
        googleCloudApiService.getAllBehaviours()));
  }

  @PostMapping("/update-profile-image")
  public ResponseEntity<ResponseObject> updateProfileImage(
      @RequestPart("avatarImage") MultipartFile avatarImage) throws IOException {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "Profile image updated successfully",
        userService.updateProfilePicture(avatarImage)));
  }

  @PostMapping("update-password")
  public ResponseEntity<ResponseObject> updatePassword(@RequestBody UpdatePasswordDTO updatePasswordDTO) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "Password updated successfully",
        userService.updatePassword(updatePasswordDTO.getOldPassword(), updatePasswordDTO.getNewPassword())));
  }

  @PostMapping("/update-hobbies")
  public ResponseEntity<ResponseObject> updateHobbies(@RequestBody UpdateHobbiesDTO hobbies) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "Hobbies updated successfully",
        userService.updateHobbies(hobbies.getHobbies())));
  }

}