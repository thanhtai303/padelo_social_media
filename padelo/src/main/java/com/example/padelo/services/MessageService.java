package com.example.padelo.services;

import com.example.padelo.dtos.ChatMessageDTO;
import com.example.padelo.entities.ChatRoom;
import com.example.padelo.entities.Message;
import com.example.padelo.entities.SecretMessage;
import com.example.padelo.entities.User;
import com.example.padelo.repositories.ChatRoomRepository;
import com.example.padelo.repositories.MessageRepository;
import com.example.padelo.repositories.SecretBioRepository;
import com.example.padelo.repositories.SecretMessageRepository;
import com.example.padelo.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.ByteString;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

        @Autowired
        private MessageRepository messageRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private ChatRoomRepository chatRoomRepository;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        GoogleCloudStorageService storageService;

        @Autowired
        private SimpMessagingTemplate messagingTemplate;

        @Autowired
        private SecretBioRepository secretBioRepository;

        @Autowired
        private SecretMessageRepository secretMessageRepository;

        @KafkaListener(topics = "${spring.kafka.topic.messages}", groupId = "${spring.kafka.consumer.group-id}")
        @Transactional
        public void consumeChatMessage(String messageJson) {
                try {

                        ChatMessageDTO messageDTO = objectMapper.readValue(messageJson, ChatMessageDTO.class);
                        System.out.println("Received message: " + messageDTO);

                        if (messageDTO.getChatType().toString().equals("SECRET")) {
                                SecretMessage secretMessage = new SecretMessage();
                                secretMessage.setContent(messageDTO.getContent());
                                secretMessage.setSender(secretBioRepository.findById(messageDTO.getSenderId()).get());
                                secretMessage.setReceiver(
                                                secretBioRepository.findById(messageDTO.getReceiverId()).get());
                                secretMessage.setSentAt(LocalDateTime.now());
                                secretMessage.setRoomId(messageDTO.getRoomId());

                                secretMessageRepository.save(secretMessage);
                                System.out.println("Saved secret message to database: " + secretMessage);
                                return;

                        }

                        // Validate sender and receiver
                        User sender = userRepository.findById(messageDTO.getSenderId())
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Sender not found: " + messageDTO.getSenderId()));
                        User receiver = userRepository.findById(messageDTO.getReceiverId())
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Receiver not found: " + messageDTO.getReceiverId()));

                        // Find or create chat room
                        ChatRoom chatRoom = chatRoomRepository.findByUser1AndUser2(messageDTO.getSenderId(),
                                        messageDTO.getReceiverId());
                        if (chatRoom == null) {
                                chatRoom = new ChatRoom(messageDTO.getSenderId(), messageDTO.getReceiverId());
                                chatRoom = chatRoomRepository.save(chatRoom);
                                System.out.println("Created new chat room with ID: " + chatRoom.getId());
                        }

                        // Validate roomId
                        Long roomId = Long.parseLong(messageDTO.getRoomId());
                        if (!chatRoom.getId().equals(roomId)) {
                                throw new IllegalArgumentException(
                                                "Invalid roomId: " + roomId + ", expected: " + chatRoom.getId());
                        }

                        String publicUrl = null;
                        if (messageDTO.getImgBase64() != null && !messageDTO.getImgBase64().isEmpty()) {
                                byte[] imageBytes = Base64.getDecoder().decode(messageDTO.getImgBase64());
                                ByteString byteString = ByteString.copyFrom(imageBytes);
                                publicUrl = storageService.uploadFileAndGetPublicURL(byteString, "png");
                        }

                        // Convert to Message entity and save
                        Message message = new Message();
                        message.setContent(messageDTO.getContent());
                        message.setImageUrl(publicUrl == null ? null : publicUrl);
                        message.setSentAt(new Date());
                        message.setSender(sender);
                        message.setReceiver(receiver);
                        message.setChatRoom(chatRoom);
                        messageRepository.save(message);
                        System.out.println("Saved message to database: " + message);

                        // Notify receiver if online
                        if (this.isUserOnline(messageDTO.getReceiverId())) {
                                messagingTemplate.convertAndSend("/topic/messages/" + messageDTO.getRoomId(),
                                                messageDTO);
                                System.out.println(
                                                "Notified receiver " + messageDTO.getReceiverId() + " via WebSocket");
                        } else {
                                System.out.println("Receiver " + messageDTO.getReceiverId() + " is offline");
                        }

                } catch (Exception e) {
                        System.err.println("Error processing Kafka message: " + messageJson);
                        e.printStackTrace();
                }
        }

        public boolean isUserOnline(int userId) {
                Date threshold = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
                User user = userRepository.findById(userId).orElse(null);
                return user != null && user.getLastSeen() != null && user.getLastSeen().after(threshold);
        }

        public List<Message> getMessagesByRoomId(Long roomId) {
                return messageRepository.findByChatRoomId(roomId);
        }

        public List<SecretMessage> getSecretMessagesByRoomId(UUID roomId) {
                return secretMessageRepository.findByRoomId(roomId.toString());
        }
}