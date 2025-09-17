package com.example.padelo.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.padelo.entities.ChatRoom;
import com.example.padelo.repositories.ChatRoomRepository;
import com.example.padelo.repositories.UserRepository;

@Service
public class ChatRoomService {

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private UserRepository userRepository;

    public void createChatRoom(int user1, int user2) {
        chatRoomRepository.save(new ChatRoom(user1, user2));
    }

    public ChatRoom getChatRoomWithFriend(int friendId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        var myId = user.getId();
        return chatRoomRepository.findByUser1AndUser2(myId, friendId);
    }

}
