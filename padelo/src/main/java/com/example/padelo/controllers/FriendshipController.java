package com.example.padelo.controllers;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.FriendshipService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data/friendships")
public class FriendshipController {

  @Autowired
  private FriendshipService friendshipService;

  @GetMapping("/status")
  public ResponseEntity<ResponseObject> getFriendshipStatus(@RequestParam int friendId) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "get friend status success",
        friendshipService.checkFriendshipStatus(friendId)));
  }

  @PostMapping("/send")
  public ResponseEntity<ResponseObject> sendFriendRequest(@RequestParam int friendId) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "send friend request success",
        friendshipService.sendFriendRequest(friendId)));
  }

  @PostMapping("/accept")
  public ResponseEntity<ResponseObject> acceptFriendRequest(@RequestParam int friendId) {
    var status = friendshipService.acceptFriendRequest(friendId);
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "accept friend request success", status));
  }

  @PostMapping("/reject")
  public ResponseEntity<ResponseObject> rejectFriendRequest(@RequestParam int friendId) {
    var status = friendshipService.rejectFriendRequest(friendId);
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "reject friend request success", status));
  }

  @PostMapping("/remove")
  public ResponseEntity<ResponseObject> removeFriend(@RequestParam int friendId) {
    var status = friendshipService.removeFriend(friendId);
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "remove friend success", status));
  }

  @GetMapping("/friends")
  public ResponseEntity<ResponseObject> getFriends() {
    return ResponseEntity
        .ok(new ResponseObject("success", "200", null, "get all friends success",
            friendshipService.getFriendsAndMatchedSecretBioDTO()));
  }

  @PostMapping("/cancel")
  public ResponseEntity<ResponseObject> cancelRequest(@RequestParam int friendId) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "cancel request success",
        friendshipService.cancelFriendRequest(friendId)));
  }

  @GetMapping("/suggest-friends")
  public ResponseEntity<ResponseObject> suggestFriends(@RequestParam int userId) {
    return ResponseEntity.ok(new ResponseObject("success", "200", null, "suggest friends success",
        friendshipService.suggestFriends(userId)));
  }
}