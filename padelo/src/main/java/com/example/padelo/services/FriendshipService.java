package com.example.padelo.services;

import com.example.padelo.dtos.FriendshipDTO;
import com.example.padelo.dtos.GetFriendsAndMatchedSecretBioDTO;
import com.example.padelo.dtos.GetListFriendsDTO;
import com.example.padelo.dtos.NotificationRequestDto;
import com.example.padelo.entities.Friendship;
import com.example.padelo.entities.User;
import com.example.padelo.enums.FriendshipStatus;
import com.example.padelo.mappers.UserMapper;
import com.example.padelo.repositories.FriendshipRepository;
import com.example.padelo.repositories.NotificationRepository;
import com.example.padelo.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class FriendshipService {
  @Autowired
  private UserMapper userMapper;

  @Autowired
  private FriendshipRepository friendshipRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ChatRoomService chatRoomService;

  @Autowired
  private NotificationService notificationService;

  @Autowired
  private NotificationRepository notificationRepository;

  @Autowired
  private MatchSecretBioService matchSecretBioService;

  @Transactional
  public long countFriends(int userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
    return friendshipRepository.countMutualFriendsByUser(user);
  }

  @Transactional
  public FriendshipDTO rejectFriendRequest(int friendId) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));
    friendshipRepository.deleteFriendshipRecords(user, friend);

    var notiData = notificationRepository.findByReceiverIdAndSenderId(user.getId(), friendId);
    notificationRepository.delete(notiData);

    FriendshipDTO friendshipDTO = new FriendshipDTO();
    friendshipDTO.setReceiver(friend);
    friendshipDTO.setSender(user);
    friendshipDTO.setStatus(FriendshipStatus.STRANGER);

    return friendshipDTO;
  }

  @Transactional
  public FriendshipDTO cancelFriendRequest(int friendId) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));

    var userToFriend = friendshipRepository.findByUserAndFriend(user, friend);
    if (userToFriend.isPresent() && userToFriend.get().getStatus() == FriendshipStatus.PENDING) {
      friendshipRepository.deleteFriendshipRecords(user, friend);

      FriendshipDTO friendshipDTO = new FriendshipDTO();
      friendshipDTO.setReceiver(userToFriend.get().getFriend());
      friendshipDTO.setSender(userToFriend.get().getUser());
      friendshipDTO.setStatus(FriendshipStatus.STRANGER);

      return friendshipDTO;
    }
    FriendshipDTO friendshipDTO = new FriendshipDTO();
    friendshipDTO.setReceiver(friend);
    friendshipDTO.setSender(user);
    friendshipDTO.setStatus(FriendshipStatus.STRANGER);

    return friendshipDTO;
  }

  @Transactional
  public FriendshipStatus checkFriendshipStatus(int friendId) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));
    boolean userToFriend = friendshipRepository.existsByUserAndFriend(user, friend);
    boolean friendToUser = friendshipRepository.existsByUserAndFriend(friend, user);

    if (user.getId() == friend.getId()) {
      return FriendshipStatus.MYSELF;
    }

    if (userToFriend && friendToUser) {
      return FriendshipStatus.ACCEPTED;
    } else if (userToFriend) {
      return FriendshipStatus.PENDING;
    } else if (friendToUser) {
      return FriendshipStatus.RECIEVE;
    } else {
      return FriendshipStatus.STRANGER;
    }
  }

  @Transactional
  public FriendshipDTO acceptFriendRequest(int friendId) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }

    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));

    if (friendshipRepository.existsByUserAndFriend(friend, user)) {

      var friendship = friendshipRepository.findByUserAndFriend(friend, user)
          .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

      friendship.setStatus(FriendshipStatus.ACCEPTED);
      friendship.setUser(user);
      friendship.setFriend(friend);
      friendshipRepository.save(friendship);

      FriendshipDTO friendshipDTO = new FriendshipDTO();
      friendshipDTO.setReceiver(friendship.getUser());
      friendshipDTO.setSender(friendship.getFriend());
      friendshipDTO.setStatus(friendship.getStatus());

      NotificationRequestDto request = new NotificationRequestDto();
      request.setSenderId(user.getId());
      request.setReceiverId(friend.getId());
      request.setMessage(user.getFirstName() + " " + user.getLastName() + " has accepted your friend request!");
      request.setTarget(friend.getNotificationToken());
      notificationService.acceptFriendRequestNotification(request);
      chatRoomService.createChatRoom(user.getId(), friendId);

      var notiData = notificationRepository.findByReceiverIdAndSenderId(user.getId(), friendId);
      notificationRepository.delete(notiData);

      return friendshipDTO;
    }

    var friendship = friendshipRepository.findByUserAndFriend(user, friend)
        .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));
    FriendshipDTO friendshipDTO = new FriendshipDTO();
    friendshipDTO.setReceiver(friendship.getUser());
    friendshipDTO.setSender(friendship.getFriend());
    friendshipDTO.setStatus(friendship.getStatus());

    return friendshipDTO;

  }

  @Transactional
  public FriendshipDTO sendFriendRequest(int friendId) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    var userId = user.getId();
    if (userId == friendId) {
      throw new IllegalArgumentException("Cannot add self as friend");
    }
    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));
    if (friendshipRepository.existsByUserAndFriend(user, friend)) {
      var friendship = friendshipRepository.findByUserAndFriend(user, friend)
          .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

      FriendshipDTO friendshipDTO = new FriendshipDTO();
      friendshipDTO.setReceiver(friendship.getFriend());
      friendshipDTO.setSender(friendship.getUser());
      friendshipDTO.setStatus(friendship.getStatus());
      return friendshipDTO;
    }
    if (friendshipRepository.existsByUserAndFriend(friend, user)) {
      var friendship = friendshipRepository.findByUserAndFriend(friend, user)
          .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));
      friendship.setStatus(FriendshipStatus.ACCEPTED);
      friendshipRepository.save(friendship);

      FriendshipDTO friendshipDTO = new FriendshipDTO();
      friendshipDTO.setReceiver(friendship.getUser());
      friendshipDTO.setSender(friendship.getFriend());
      friendshipDTO.setStatus(friendship.getStatus());

      NotificationRequestDto request = new NotificationRequestDto();
      request.setSenderId(user.getId());
      request.setReceiverId(friend.getId());
      request.setMessage(user.getFirstName() + " " + user.getLastName() + " has send you a friend request!");
      request.setTarget(friend.getNotificationToken());
      notificationService.sendFriendRequestNotification(request);

      chatRoomService.createChatRoom(user.getId(), friendId);

      return friendshipDTO;
    }
    // Create a new friendship record
    Friendship friendship = new Friendship();
    friendship.setUser(user);
    friendship.setFriend(friend);
    friendship.setStatus(FriendshipStatus.PENDING);
    friendshipRepository.save(friendship);
    FriendshipDTO friendshipDTO = new FriendshipDTO();
    friendshipDTO.setReceiver(friend);
    friendshipDTO.setSender(user);
    friendshipDTO.setStatus(FriendshipStatus.PENDING);

    // Send notification to friend
    NotificationRequestDto request = new NotificationRequestDto();
    request.setSenderId(user.getId());
    request.setReceiverId(friend.getId());
    request.setMessage(user.getFirstName() + " " + user.getLastName() + " has sent you a friend request!");
    request.setTarget(friend.getNotificationToken());
    notificationService.sendFriendRequestNotification(request);

    return friendshipDTO;

  }

  @Transactional
  public FriendshipDTO removeFriend(int friendId) {

    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    User friend = userRepository.findById(friendId)
        .orElseThrow(() -> new IllegalArgumentException("Friend not found"));
    friendshipRepository.deleteFriendshipRecords(user, friend);

    FriendshipDTO friendshipDTO = new FriendshipDTO();
    friendshipDTO.setReceiver(friend);
    friendshipDTO.setSender(user);
    friendshipDTO.setStatus(FriendshipStatus.STRANGER);
    return friendshipDTO;

  }

  public List<GetListFriendsDTO> getFriends() {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    List<GetListFriendsDTO> data = new ArrayList<>();
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    }
    var friends = friendshipRepository.findMutualFriendsByUser(user.getId());
    for (User friend : friends) {
      if (isUserOnline(friend.getId())) {
        friend.setOnline(true);
      } else {
        friend.setOnline(false);
      }
      GetListFriendsDTO friendDTO = userMapper.toGetListFriendsDTO(friend);
      friendDTO.setChatRoom(chatRoomService.getChatRoomWithFriend(friend.getId()));
      data.add(friendDTO);
    }
    return data;
  }

  public List<User> getAllFriendsOfUser(int userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
    return friendshipRepository.findMutualFriendsByUser(user.getId());
  }

  public boolean isUserOnline(int userId) {
    Date threshold = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
    User user = userRepository.findById(userId).orElse(null);
    return user != null && user.getLastSeen() != null && user.getLastSeen().after(threshold);
  }

  public List<User> suggestFriends(int userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));

    var data = friendshipRepository.findFriendsOfFriendsExcludingUserAndDirectFriends(user.getId());
    return data;
  }

  public GetFriendsAndMatchedSecretBioDTO getFriendsAndMatchedSecretBioDTO() {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    GetFriendsAndMatchedSecretBioDTO data = new GetFriendsAndMatchedSecretBioDTO();
    if (user == null) {
      throw new IllegalArgumentException("User not found");
    } else {
      data.setFriends(this.getFriends());
      data.setMatchedSecretBios(matchSecretBioService.getMatches());
      return data;
    }
  }
}
