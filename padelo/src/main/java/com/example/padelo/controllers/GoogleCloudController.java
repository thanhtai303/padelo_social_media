package com.example.padelo.controllers;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.padelo.dtos.GenerateAvatarRequest;
import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.GoogleCloudApiService;

@RestController
@RequestMapping("/data/google-cloud")
public class GoogleCloudController {

  @Autowired
  private GoogleCloudApiService googleCloudApiService;

  @PostMapping("/generate-image")
  public ResponseEntity<ResponseObject> generateImage(@RequestParam String prompt) throws IOException {
    String imageUrl = googleCloudApiService.callVertexAIAndUploadToGCS(prompt);
    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "Image generated successfully", imageUrl));
  }

  @PostMapping("/generate-avatar")
  public ResponseEntity<ResponseObject> generateAvatar(@RequestBody GenerateAvatarRequest request) throws IOException {
    String imageUrl = googleCloudApiService.makeAvatar(request);
    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "Avatar generated successfully", imageUrl));
  }
}
