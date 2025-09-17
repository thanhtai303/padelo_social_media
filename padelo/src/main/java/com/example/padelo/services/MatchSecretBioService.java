package com.example.padelo.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.padelo.dtos.GetListMatchSecretBio;
import com.example.padelo.dtos.NotificationRequestDto;
import com.example.padelo.dtos.SecretBioDTO;
import com.example.padelo.entities.MatchSecretBio;
import com.example.padelo.entities.SecretBio;
import com.example.padelo.entities.User;
import com.example.padelo.enums.FriendshipStatus;
import com.example.padelo.repositories.MatchSecretBioRepository;
import com.example.padelo.repositories.NotificationRepository;
import com.example.padelo.repositories.SecretBioRepository;
import com.example.padelo.repositories.UserRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MatchSecretBioService {

    @Autowired
    private MatchSecretBioRepository matchSecretBioRepository;

    @Autowired
    private SecretBioRepository secretBioRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Transactional
    public long countMatches(int senderId) {
        SecretBio sender = secretBioRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        return matchSecretBioRepository.countMutualMatchesBySender(sender);
    }

    @Transactional
    public SecretBioDTO rejectMatchRequest(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        matchSecretBioRepository.deleteMatchRecords(senderBio, receiver);

        SecretBioDTO matchDTO = new SecretBioDTO();
        matchDTO.setReceiver(receiver);
        matchDTO.setSender(senderBio);
        matchDTO.setStatus(FriendshipStatus.STRANGER);

        return matchDTO;
    }

    @Transactional
    public SecretBioDTO cancelMatchRequest(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        Optional<MatchSecretBio> senderToReceiver = matchSecretBioRepository.findBySenderAndReceiver(senderBio,
                receiver);
        if (senderToReceiver.isPresent() && senderToReceiver.get().getStatus() == FriendshipStatus.PENDING) {
            matchSecretBioRepository.deleteMatchRecords(senderBio, receiver);

            SecretBioDTO matchDTO = new SecretBioDTO();
            matchDTO.setReceiver(senderToReceiver.get().getReceiver());
            matchDTO.setSender(senderToReceiver.get().getSender());
            matchDTO.setStatus(FriendshipStatus.STRANGER);

            return matchDTO;
        }
        SecretBioDTO matchDTO = new SecretBioDTO();
        matchDTO.setReceiver(receiver);
        matchDTO.setSender(senderBio);
        matchDTO.setStatus(FriendshipStatus.STRANGER);

        return matchDTO;
    }

    @Transactional
    public FriendshipStatus checkMatchStatus(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        boolean senderToReceiver = matchSecretBioRepository.existsBySenderAndReceiver(senderBio, receiver);
        boolean receiverToSender = matchSecretBioRepository.existsBySenderAndReceiver(receiver, senderBio);

        if (senderBio.getId() == receiver.getId()) {
            return FriendshipStatus.MYSELF;
        }

        if (senderToReceiver && receiverToSender) {
            return FriendshipStatus.ACCEPTED;
        } else if (senderToReceiver) {
            return FriendshipStatus.PENDING;
        } else if (receiverToSender) {
            return FriendshipStatus.PENDING;
        } else {
            return FriendshipStatus.STRANGER;
        }
    }

    @Transactional
    public SecretBioDTO acceptMatchRequest(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }

        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));

        if (matchSecretBioRepository.existsBySenderAndReceiver(receiver, senderBio)) {
            var match = matchSecretBioRepository.findBySenderAndReceiver(receiver, senderBio)
                    .orElseThrow(() -> new IllegalArgumentException("Match not found"));

            match.setStatus(FriendshipStatus.ACCEPTED);
            match.setSender(senderBio);
            match.setReceiver(receiver);
            var chatRoomId = generateChatRoomId();
            var isExistChatRoomId = matchSecretBioRepository.existsByChatRoomId(chatRoomId);
            while (isExistChatRoomId) {
                chatRoomId = generateChatRoomId();
                isExistChatRoomId = matchSecretBioRepository.existsByChatRoomId(chatRoomId);
            }
            match.setChatRoomId(chatRoomId);
            matchSecretBioRepository.save(match);

            SecretBioDTO matchDTO = new SecretBioDTO();
            matchDTO.setReceiver(match.getSender());
            matchDTO.setSender(match.getReceiver());
            matchDTO.setStatus(match.getStatus());

            var receiverUser = userRepository.findById(receiver.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Receiver user not found"));

            NotificationRequestDto request = new NotificationRequestDto();
            request.setSenderId(sender.getId());
            request.setReceiverId(receiverUser.getId());
            request.setMessage(senderBio.getNickName()
                    + " has accepted your match secret profile request!");
            request.setTarget(receiverUser.getNotificationToken());
            notificationService.acceptMatchRequestNotification(request);

            var notiData = notificationRepository.findByReceiverIdAndSenderId(receiver.getId(), sender.getId());
            notificationRepository.delete(notiData);

            return matchDTO;
        }

        var match = matchSecretBioRepository.findBySenderAndReceiver(senderBio, receiver)
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));
        SecretBioDTO matchDTO = new SecretBioDTO();
        matchDTO.setReceiver(match.getSender());
        matchDTO.setSender(match.getReceiver());
        matchDTO.setStatus(match.getStatus());

        return matchDTO;
    }

    @Transactional
    public SecretBioDTO sendMatchRequest(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        var senderId = sender.getId();
        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        SecretBio senderBio = secretBioRepository.findByUserId(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));

        if (senderBio.getId() == receiverId) {
            throw new IllegalArgumentException("Cannot add self as match");
        }
        if (matchSecretBioRepository.existsBySenderAndReceiver(senderBio, receiver)) {
            var match = matchSecretBioRepository.findBySenderAndReceiver(senderBio, receiver)
                    .orElseThrow(() -> new IllegalArgumentException("Match not found"));

            SecretBioDTO matchDTO = new SecretBioDTO();
            matchDTO.setReceiver(match.getReceiver());
            matchDTO.setSender(match.getSender());
            matchDTO.setStatus(match.getStatus());
            return matchDTO;
        }
        if (matchSecretBioRepository.existsBySenderAndReceiver(receiver, senderBio)) {
            var match = matchSecretBioRepository.findBySenderAndReceiver(receiver, senderBio)
                    .orElseThrow(() -> new IllegalArgumentException("Match not found"));
            match.setStatus(FriendshipStatus.ACCEPTED);
            var chatRoomId = generateChatRoomId();
            var isExistChatRoomId = matchSecretBioRepository.existsByChatRoomId(chatRoomId);
            while (isExistChatRoomId) {
                chatRoomId = generateChatRoomId();
                isExistChatRoomId = matchSecretBioRepository.existsByChatRoomId(chatRoomId);
            }
            match.setChatRoomId(chatRoomId);
            matchSecretBioRepository.save(match);

            SecretBioDTO matchDTO = new SecretBioDTO();
            matchDTO.setReceiver(match.getSender());
            matchDTO.setSender(match.getReceiver());
            matchDTO.setStatus(match.getStatus());

            return matchDTO;
        }
        // Create a new match record
        MatchSecretBio match = new MatchSecretBio();
        match.setSender(senderBio);
        match.setReceiver(receiver);
        match.setStatus(FriendshipStatus.PENDING);
        matchSecretBioRepository.save(match);
        SecretBioDTO matchDTO = new SecretBioDTO();
        matchDTO.setReceiver(receiver);
        matchDTO.setSender(senderBio);
        matchDTO.setStatus(FriendshipStatus.PENDING);

        var friend = userRepository.findById(receiver.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Friend user not found"));

        NotificationRequestDto request = new NotificationRequestDto();
        request.setSenderId(sender.getId());
        request.setReceiverId(friend.getId());
        request.setMessage(
                sender.getFirstName() + " " + sender.getLastName() + " has send you a match secret profile request!");
        request.setTarget(friend.getNotificationToken());
        notificationService.sendMatchRequestNotification(request);

        return matchDTO;
    }

    @Transactional
    public SecretBioDTO removeMatch(int receiverId) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio receiver = secretBioRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        matchSecretBioRepository.deleteMatchRecords(senderBio, receiver);

        SecretBioDTO matchDTO = new SecretBioDTO();
        matchDTO.setReceiver(receiver);
        matchDTO.setSender(senderBio);
        matchDTO.setStatus(FriendshipStatus.STRANGER);
        return matchDTO;
    }

    public List<GetListMatchSecretBio> getMatches() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        List<GetListMatchSecretBio> data = new ArrayList<>();
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        var matches = matchSecretBioRepository.findMutualMatchesBySender(senderBio.getId());
        for (SecretBio match : matches) {
            GetListMatchSecretBio matchDTO = new GetListMatchSecretBio();
            matchDTO.setId(match.getId());
            matchDTO.setNickName(match.getNickName());
            matchDTO.setAiAvatar(match.getAiAvatar());
            matchDTO.setZodiac(match.getZodiac());
            matchDTO.setAge(match.getAge());
            matchDTO.setGender(match.getGender());
            matchDTO.setCountry(match.getCountry());
            matchDTO.setAboutMe(match.getAboutMe());
            matchDTO.setHobbies(match.getHobbies());
            matchDTO.setSkinColor(match.getSkinColor());
            matchDTO.setTattoo(match.getTattoo());
            matchDTO.setUserId(match.getUser().getId());
            matchDTO.setOnline(match.getUser().isOnline());
            var chatRoom = matchSecretBioRepository.findBySenderAndReceiver(senderBio, match);
            if (chatRoom.isPresent()) {
                matchDTO.setChatRoomId(chatRoom.get().getChatRoomId());
            } else {
                matchDTO.setChatRoomId(matchSecretBioRepository.findBySenderAndReceiver(match, senderBio)
                        .orElseThrow(() -> new IllegalArgumentException("Chat room not found")).getChatRoomId());
            }
            data.add(matchDTO);
        }
        return data;
    }

    public List<SecretBio> getAllMatchesOfSender(int senderId) {
        SecretBio sender = secretBioRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        return matchSecretBioRepository.findMutualMatchesBySender(sender.getId());
    }

    public boolean isUserOnline(int senderId) {
        Date threshold = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
        SecretBio sender = secretBioRepository.findById(senderId).orElse(null);
        User user = userRepository.findById(sender.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return sender != null && user.getLastSeen() != null && user.getLastSeen().after(threshold);
    }

    public List<SecretBio> suggestMatches(int senderId) {
        SecretBio sender = secretBioRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        return matchSecretBioRepository.findMatchesOfMatchesExcludingSenderAndDirectMatches(sender.getId());
    }

    private String generateChatRoomId() {
        return UUID.randomUUID().toString();
    }

    public List<SecretBio> findSentOrReceivedMatchRequests() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var sender = userRepository.findByEmail(userMail);
        List<SecretBio> data = new ArrayList<>();
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found");
        }
        SecretBio senderBio = secretBioRepository.findByUserId(sender.getId())
                .orElseThrow(() -> new IllegalArgumentException("Sender's SecretBio not found"));
        data.add(senderBio);
        var receivedRequest = matchSecretBioRepository.findByReceiverId(senderBio.getId());
        var sentRequests = matchSecretBioRepository.findBySenderId(senderBio.getId());
        data.addAll(receivedRequest.stream().map(MatchSecretBio::getSender).toList());
        data.addAll(sentRequests.stream().map(MatchSecretBio::getReceiver).toList());
        return data;
    }
}