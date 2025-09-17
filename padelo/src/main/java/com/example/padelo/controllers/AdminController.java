package com.example.padelo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.entities.User;
import com.example.padelo.services.AdminServices;

@RestController
@RequestMapping("/data/admin")
public class AdminController {

    @Autowired
    private AdminServices adminServices;

    @GetMapping("/is-admin")
    public ResponseEntity<ResponseObject> isAdmin() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Admin check success",
                adminServices.isAdmin()));
    }

    @GetMapping("/total-users")
    public ResponseEntity<ResponseObject> getTotalUsers() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get total users success",
                adminServices.getTotalUsers()));
    }

    @GetMapping("/total-active-users")
    public ResponseEntity<ResponseObject> getTotalActiveUsers() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get total active users success",
                adminServices.getTotalActiveUsers()));
    }

    @GetMapping("/total-inactive-users")
    public ResponseEntity<ResponseObject> getTotalInactiveUsers() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get total inactive users success",
                adminServices.getTotalInactiveUsers()));
    }

    @GetMapping("/all-users")
    public ResponseEntity<ResponseObject> getAllUsers() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get all users success",
                adminServices.getAllUsers()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ResponseObject> getUserById(@PathVariable int userId) {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get user by ID success",
                adminServices.getUserById(userId)));
    }

    @DeleteMapping("/user/{userId}")
    public ResponseEntity<ResponseObject> deleteUserById(@PathVariable int userId) {
        adminServices.deleteUserById(userId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Delete user success", null));
    }

    @PutMapping("/user/{userId}/enable")
    public ResponseEntity<ResponseObject> enableUser(@PathVariable int userId) {
        adminServices.enableUser(userId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Enable user success", null));
    }

    @PutMapping("/user/{userId}/disable")
    public ResponseEntity<ResponseObject> disableUser(@PathVariable int userId) {
        adminServices.disableUser(userId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Disable user success", null));
    }

    @PutMapping("/user")
    public ResponseEntity<ResponseObject> updateUser(@RequestBody User user) {
        adminServices.updateUser(user);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Update user success", null));
    }

    @PostMapping("/user")
    public ResponseEntity<ResponseObject> createUser(@RequestBody User user) {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Create user success",
                adminServices.createUser(user)));
    }

    @GetMapping("/all-posts")
    public ResponseEntity<ResponseObject> getAllPosts() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get all posts success",
                adminServices.getAllPosts()));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<ResponseObject> getPostById(@PathVariable int postId) {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get post by ID success",
                adminServices.getPostById(postId)));
    }

    @DeleteMapping("/post/{postId}")
    public ResponseEntity<ResponseObject> deletePostById(@PathVariable int postId) {
        adminServices.deletePostById(postId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Delete post success", null));
    }

    @PutMapping("/post/{postId}/approve")
    public ResponseEntity<ResponseObject> approvePost(@PathVariable int postId) {
        adminServices.approvePost(postId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Approve post success", null));
    }

    @PutMapping("/post/{postId}/reject")
    public ResponseEntity<ResponseObject> rejectPost(@PathVariable int postId) {
        adminServices.rejectPost(postId);
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Reject post success", null));
    }

    @GetMapping("/posts/stats/hourly")
    public ResponseEntity<ResponseObject> getTotalCreatedPostPerHour() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get hourly post stats success",
                adminServices.getTotalCreatedPostPerHour()));
    }

    @GetMapping("/posts/stats/daily")
    public ResponseEntity<ResponseObject> getTotalCreatedPostPerDay() {
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Get daily post stats success",
                adminServices.getTotalCreatedPostPerDay()));
    }
}