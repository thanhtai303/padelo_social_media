package com.example.padelo.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.padelo.dtos.CreateSecretBioDto;
import com.example.padelo.dtos.GetListMatchSecretBio;
import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.dtos.SecretBioDTO;
import com.example.padelo.entities.SecretBio;
import com.example.padelo.enums.FriendshipStatus;
import com.example.padelo.services.MatchSecretBioService;
import com.example.padelo.services.SecretBioService;

@RestController
@RequestMapping("/data/secret-bio")
public class SecretBioController {

    @Autowired
    private SecretBioService secretBioService;

    @Autowired
    private MatchSecretBioService matchSecretBioService;

    @PostMapping("/create-secret-bio")
    public ResponseEntity<ResponseObject> createSecretBio(@RequestBody CreateSecretBioDto createSecretBioDto) {
        var secretBio = secretBioService.createSecretBio(createSecretBioDto);
        if (secretBio == null) {
            return ResponseEntity.ok(new ResponseObject("error", "400", null, "Failed to create secret bio", null));
        }
        return ResponseEntity
                .ok(new ResponseObject("success", "200", null, "Secret bio created successfully", secretBio));
    }

    @GetMapping("/matches")
    public ResponseEntity<ResponseObject> getMatches() {
        try {
            var matches = secretBioService.findMatchingSecretBios();
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Retrieved matches successfully", matches));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseObject("error", "400", null, e.getMessage(), null));
        }

    }

    @GetMapping("/get-secret-bio")
    public ResponseEntity<ResponseObject> getSecretBio() {
        try {
            var secretBio = secretBioService.getCurrentUserSecretBio();
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Retrieved secret bio successfully",
                    secretBio));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseObject("error", "400", null, e.getMessage(), null));
        }
    }

    @PutMapping("/update-secret-bio")
    public ResponseEntity<ResponseObject> updateSecretBio(@RequestBody CreateSecretBioDto createSecretBioDto) {
        try {
            var updatedSecretBio = secretBioService.updateSecretBio(createSecretBioDto);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Secret bio updated successfully",
                    updatedSecretBio));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ResponseObject("error", "400", null, e.getMessage(), null));
        }
    }

    @GetMapping("/count/{senderId}")
    public ResponseEntity<ResponseObject> countMatches(@PathVariable int senderId) {
        try {
            long count = matchSecretBioService.countMatches(senderId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null, "Matches counted successfully", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to count matches", null));
        }
    }

    @PostMapping("/reject/{receiverId}")
    public ResponseEntity<ResponseObject> rejectMatchRequest(@PathVariable int receiverId) {
        try {
            SecretBioDTO matchDTO = matchSecretBioService.rejectMatchRequest(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match request rejected successfully", matchDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to reject match request", null));
        }
    }

    @PostMapping("/cancel/{receiverId}")
    public ResponseEntity<ResponseObject> cancelMatchRequest(@PathVariable int receiverId) {
        try {
            SecretBioDTO matchDTO = matchSecretBioService.cancelMatchRequest(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match request cancelled successfully", matchDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to cancel match request", null));
        }
    }

    @GetMapping("/status/{receiverId}")
    public ResponseEntity<ResponseObject> checkMatchStatus(@PathVariable int receiverId) {
        try {
            FriendshipStatus status = matchSecretBioService.checkMatchStatus(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match status retrieved successfully", status));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to retrieve match status", null));
        }
    }

    @PostMapping("/accept/{receiverId}")
    public ResponseEntity<ResponseObject> acceptMatchRequest(@PathVariable int receiverId) {
        try {
            SecretBioDTO matchDTO = matchSecretBioService.acceptMatchRequest(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match request accepted successfully", matchDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to accept match request", null));
        }
    }

    @PostMapping("/send/{receiverId}")
    public ResponseEntity<ResponseObject> sendMatchRequest(@PathVariable int receiverId) {
        try {
            SecretBioDTO matchDTO = matchSecretBioService.sendMatchRequest(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match request sent successfully", matchDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to send match request", null));
        }
    }

    @PostMapping("/remove/{receiverId}")
    public ResponseEntity<ResponseObject> removeMatch(@PathVariable int receiverId) {
        try {
            SecretBioDTO matchDTO = matchSecretBioService.removeMatch(receiverId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Match removed successfully", matchDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to remove match", null));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<ResponseObject> getMatchesWithMe() {
        try {
            List<GetListMatchSecretBio> matches = matchSecretBioService.getMatches();
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Matches retrieved successfully", matches));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to retrieve matches", null));
        }
    }

    @GetMapping("/all/{senderId}")
    public ResponseEntity<ResponseObject> getAllMatchesOfSender(@PathVariable int senderId) {
        try {
            List<SecretBio> matches = matchSecretBioService.getAllMatchesOfSender(senderId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "All matches retrieved successfully", matches));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to retrieve all matches", null));
        }
    }

    @GetMapping("/online/{senderId}")
    public ResponseEntity<ResponseObject> isUserOnline(@PathVariable int senderId) {
        try {
            boolean isOnline = matchSecretBioService.isUserOnline(senderId);
            return ResponseEntity
                    .ok(new ResponseObject("success", "200", null, "Online status retrieved successfully", isOnline));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("error", "400", e.getMessage(), "Failed to retrieve online status", null));
        }
    }

    @GetMapping("/suggest/{senderId}")
    public ResponseEntity<ResponseObject> suggestMatches(@PathVariable int senderId) {
        try {
            List<SecretBio> suggestions = matchSecretBioService.suggestMatches(senderId);
            return ResponseEntity.ok(new ResponseObject("success", "200", null,
                    "Match suggestions retrieved successfully", suggestions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    new ResponseObject("error", "400", e.getMessage(), "Failed to retrieve match suggestions", null));
        }
    }
}
