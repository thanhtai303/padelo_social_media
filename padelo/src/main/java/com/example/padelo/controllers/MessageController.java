package com.example.padelo.controllers;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.ChatRoomService;
import com.example.padelo.services.MessageService;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/data/chat")
public class MessageController {

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private MessageService messageService;

    @GetMapping("/room")
    public ResponseEntity<ResponseObject> getChatRoomWithFriends(@RequestParam int friendId) {
        var chatRoom = chatRoomService.getChatRoomWithFriend(friendId);
        if (chatRoom == null) {
            return ResponseEntity.ok(new ResponseObject("error", "404", null, "Chat room not found", null));
        }
        return ResponseEntity.ok(new ResponseObject("success", "200", null, "Chat room found", chatRoom));
    }

    @GetMapping("/messages")
    public ResponseEntity<ResponseObject> getMessagesByRoomId(@RequestParam Long roomId) {
        var messages = messageService.getMessagesByRoomId(roomId);
        if (messages == null || messages.isEmpty()) {
            return ResponseEntity.ok(new ResponseObject("error", "404", null, "No messages found", null));
        }
        return ResponseEntity
                .ok(new ResponseObject("success", "200", null, "Messages retrieved successfully", messages));
    }

    @GetMapping("/secret-messages")
    public ResponseEntity<ResponseObject> getSecretMessagesByRoomId(@RequestParam UUID roomId) {
        var messages = messageService.getSecretMessagesByRoomId(roomId);
        if (messages == null || messages.isEmpty()) {
            return ResponseEntity.ok(new ResponseObject("error", "404", null, "No secret messages found", null));
        }
        return ResponseEntity
                .ok(new ResponseObject("success", "200", null, "Secret messages retrieved successfully", messages));
    }
}
