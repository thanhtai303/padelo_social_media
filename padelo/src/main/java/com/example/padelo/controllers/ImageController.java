package com.example.padelo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.ImageService;

@RestController
@RequestMapping("/data/images")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @GetMapping("/all-secret-bio-images")
    public ResponseEntity<ResponseObject> getAllSecretBioImages() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "get all secret bio images success",
                imageService.getImageUrlByFieldAndUserId()));
    }
}
