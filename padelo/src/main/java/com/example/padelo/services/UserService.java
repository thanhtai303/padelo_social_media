package com.example.padelo.services;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.example.padelo.dtos.AuthenticationResponse;
import com.example.padelo.dtos.IntrospectResponse;
import com.example.padelo.dtos.LoginRequest;
import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.dtos.UserRegister;
import com.example.padelo.dtos.ViewUserProfileResponse;
import com.example.padelo.entities.ChatRoom;
import com.example.padelo.entities.ConfirmationToken;
import com.example.padelo.entities.Friendship;
import com.example.padelo.entities.PasswordResetToken;
import com.example.padelo.entities.Post;
import com.example.padelo.entities.User;
import com.example.padelo.enums.FriendshipStatus;
import com.example.padelo.mappers.UserMapper;
import com.example.padelo.repositories.ChatRoomRepository;
import com.example.padelo.repositories.ConfirmationTokenRepository;
import com.example.padelo.repositories.FriendshipRepository;
import com.example.padelo.repositories.NotificationRepository;
import com.example.padelo.repositories.PasswordResetTokenRepository;
import com.example.padelo.repositories.UserRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import lombok.experimental.NonFinal;

@Service
public class UserService {
  @Autowired
  private UserRepository userRepository;

  @Autowired
  private UserMapper userMapper;

  @Autowired
  private JavaMailSender mailSender;

  @Autowired
  private FriendshipRepository friendshipRepository;

  @Autowired
  private ConfirmationTokenRepository confirmationTokenRepository;

  @Autowired
  private FriendshipService friendshipService;

  @Autowired
  private PasswordResetTokenRepository passwordResetTokenRepository;

  @Autowired
  private GoogleCloudStorageService googleCloudStorageService;

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private PostService postService;

  @Autowired
  private ChatRoomRepository chatRoomRepository;

  @Autowired
  private NotificationRepository notificationRepository;

  @Autowired
  SecretBioService secretBioService;

  @NonFinal
  @Value("${jwt.secert-key}")
  protected String SECRET_KEY;

  public List<User> getAllUsersUser() {
    return userRepository.findAll();
  }

  public AuthenticationResponse login(LoginRequest request) {
    var user = userRepository.findByEmail(request.getEmail());
    if (user == null) {
      throw new RuntimeException("User not found");
    }
    if (user.isEnabled() == false) {
      throw new RuntimeException("User account is not activated");
    }
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    var isValid = passwordEncoder.matches(request.getPassword(), user.getPassword());
    if (!isValid) {
      throw new RuntimeException("Invalid password");
    }
    if (request.getNotificationToken() != null && !request.getNotificationToken().isEmpty()) {
      user.setNotificationToken(request.getNotificationToken());
    }
    var data = userRepository.save(user);

    var token = generateToken(user.getEmail());

    data.setPassword(null);

    var notifications = notificationRepository.findByReceiverId(data.getId());

    return new AuthenticationResponse(true, token, data, notifications);
  }

  public IntrospectResponse introspect(String token) throws JOSEException, ParseException {
    JWSVerifier verifier = new MACVerifier(SECRET_KEY.getBytes());
    SignedJWT signedJWT = SignedJWT.parse(token);
    Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();
    var verified = signedJWT.verify(verifier);
    return new IntrospectResponse(verified && expirationTime.after(new Date()));
  }

  private String generateToken(String email) {
    JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
    JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
        .subject(email)
        .issuer("http://localhost:8080")
        .issueTime(new Date())
        .expirationTime(new Date(System.currentTimeMillis() + 3600000))
        .build();

    Payload payload = new Payload(claimsSet.toJSONObject());
    JWSObject jwsObject = new JWSObject(header, payload);
    try {
      jwsObject.sign(new MACSigner(SECRET_KEY.getBytes()));

      return jwsObject.serialize();
    } catch (JOSEException e) {
      throw new RuntimeException("Error signing JWT", e);
    }
  }

  public User createUser(UserRegister newUser,
      @RequestPart(value = "avatarImage", required = false) MultipartFile avatarImage) throws IOException {
    // Validate email uniqueness
    if (userRepository.existsByEmail(newUser.getEmail())) {
      throw new RuntimeException("Email already exists");
    }

    // Validate phone number uniqueness
    if (userRepository.existsByPhoneNumber(newUser.getPhoneNumber())) {
      throw new RuntimeException("Phone number already exists");
    }

    // Map DTO to User entity
    User user = userMapper.toUser(newUser);
    user.setHobbiesList(newUser.getHobbies());
    user.setNotificationToken(newUser.getNotificationToken());

    user.setRole("USER"); // Default role

    // Encode password
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    user.setPassword(passwordEncoder.encode(user.getPassword()));

    // Upload avatar image to Google Cloud Storage if provided
    if (avatarImage != null && !avatarImage.isEmpty()) {
      String avatarUrl = googleCloudStorageService.uploadFile(avatarImage);
      user.setProfilePicture(avatarUrl);
    }

    // Save user to database
    User savedUser = userRepository.save(user);

    // Generate and save confirmation token
    String token = UUID.randomUUID().toString();
    ConfirmationToken confirmationToken = new ConfirmationToken(
        token,
        savedUser,
        LocalDateTime.now().plusHours(24));
    confirmationTokenRepository.save(confirmationToken);

    // Send confirmation email
    String confirmLink = "http://localhost:3000/signin?token=" + token;
    try {
      sendConfirmationEmail(newUser.getEmail(), confirmLink);
    } catch (MessagingException e) {
      throw new RuntimeException("Failed to send confirmation email: " + e.getMessage());
    }

    return savedUser;
  }

  public ResponseObject confirmAccount(String token) {
    ConfirmationToken confirmationToken = confirmationTokenRepository.findByToken(token)
        .orElse(null);

    if (confirmationToken == null) {
      return new ResponseObject("error", "404", "Invalid token", "Invalid or expired token", null);
    }

    if (confirmationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
      return new ResponseObject("error", "400", "Token expired", "The confirmation token has expired", null);
    }

    User user = confirmationToken.getUser();
    user.setEnabled(true);
    userRepository.save(user);

    confirmationTokenRepository.delete(confirmationToken);

    return new ResponseObject("success", "200", null, "Account activated successfully", null);
  }

  public ResponseObject resetPassword(String email) {
    User user = userRepository.findByEmail(email);
    if (user == null) {
      return new ResponseObject("error", "404", "User not found", "No user found with email: " + email, null);
    }

    String token = UUID.randomUUID().toString();
    PasswordResetToken resetToken = new PasswordResetToken(
        token,
        user,
        LocalDateTime.now().plusHours(24));
    passwordResetTokenRepository.save(resetToken);

    String resetLink = "http://localhost:3000/forgetPassword?token=" + token;
    try {
      sendResetEmail(email, resetLink);
      return new ResponseObject("success", "200", null, "Password reset email sent", null);
    } catch (MessagingException e) {
      return new ResponseObject("error", "500", e.getMessage(), "Failed to send email", null);
    }
  }

  public ResponseObject completeResetPassword(String token, String newPassword) {
    PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
        .orElse(null);

    if (resetToken == null) {
      return new ResponseObject("error", "404", "Invalid token", "Invalid or expired token", null);
    }

    if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
      return new ResponseObject("error", "400", "Token expired", "The reset token has expired", null);
    }

    User user = resetToken.getUser();
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);

    passwordResetTokenRepository.delete(resetToken);

    return new ResponseObject("success", "200", null, "Password reset successfully", null);
  }

  private void sendConfirmationEmail(String email, String confirmLink) throws MessagingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true);
    helper.setTo(email);
    helper.setSubject("Confirm Your Account");

    // HTML email content with gradient blue header and light blue outlined button
    String htmlContent = "<!DOCTYPE html>" +
        "<html lang='en'>" +
        "<head>" +
        "<meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<style>" +
        "body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }" +
        ".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }"
        +
        ".header { background: linear-gradient(90deg, #007bff, #00b7eb); color: #ffffff; padding: 20px; text-align: center; border-top-left-radius: 8px; border-top-right-radius: 8px; }"
        +
        ".header img { max-width: 150px; height: auto; margin-bottom: 10px; }" +
        ".header h1 { margin: 0; font-size: 24px; }" +
        ".content { padding: 30px; }" +
        ".content p { font-size: 16px; line-height: 1.5; color: #333333; }" +
        ".button { display: inline-block; padding: 12px 24px; background-color: #ffffff; color: #ffffff; text-decoration: none; border-radius: 5px; font-size: 16px; font-weight: bold; border: 2px solid #4dabf7; color: #4dabf7; }"
        +
        ".button:hover { background-color: #4dabf7; color: #ffffff; }" +
        ".footer { text-align: center; padding: 20px; font-size: 12px; color: #777777; }" +
        "@media only screen and (max-width: 600px) { .container { width: 100%; margin: 10px; } .header img { max-width: 120px; } }"
        +
        "</style>" +
        "</head>" +
        "<body>" +
        "<div class='container'>" +
        "<div class='header'>" +
        "<img src='https://storage.googleapis.com/padelo-avatar/logo.jpg' alt='Company Logo'>" +
        "<h1>Account Confirmation</h1>" +
        "</div>" +
        "<div class='content'>" +
        "<p>Hello,</p>" +
        "<p>Thank you for signing up! Please click the button below to confirm your account:</p>" +
        "<p style='text-align: center;'>" +
        "<a href='" + confirmLink + "' class='button'>Confirm Your Account</a>" +
        "</p>" +
        "<p>This link will expire in 24 hours. If you didn't create an account, please ignore this email.</p>" +
        "<p>Thank you,<br>Padelo</p>" +
        "</div>" +
        "<div class='footer'>" +
        "<p>&copy; 2025 Padelo. All rights reserved.</p>" +
        "</div>" +
        "</div>" +
        "</body>" +
        "</html>";

    // Plain text fallback for email clients that don't support HTML
    String plainTextContent = "Account Confirmation\n\n" +
        "Hello,\n\n" +
        "Thank you for signing up! Please click the link below to confirm your account:\n" +
        confirmLink + "\n\n" +
        "This link will expire in 24 hours. If you didn't create an account, please ignore this email.\n\n" +
        "Thank you,\nPadelo Team";

    helper.setText(plainTextContent, htmlContent);
    mailSender.send(message);
  }

  private void sendResetEmail(String email, String resetLink) throws MessagingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true);
    helper.setTo(email);
    helper.setSubject("Password Reset Request");

    // HTML email content with gradient blue header and light blue outlined button
    String htmlContent = "<!DOCTYPE html>" +
        "<html lang='en'>" +
        "<head>" +
        "<meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<style>" +
        "body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }" +
        ".container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }"
        +
        ".header { background: linear-gradient(90deg, #007bff, #00b7eb); color: #ffffff; padding: 20px; text-align: center; border-top-left-radius: 8px; border-top-right-radius: 8px; }"
        +
        ".header img { max-width: 150px; height: auto; margin-bottom: 10px; }" +
        ".header h1 { margin: 0; font-size: 24px; }" +
        ".content { padding: 30px; }" +
        ".content p { font-size: 16px; line-height: 1.5; color: #333333; }" +
        ".button { display: inline-block; padding: 12px 24px; background-color: #ffffff; color: #ffffff; text-decoration: none; border-radius: 5px; font-size: 16px; font-weight: bold; border: 2px solid #4dabf7; color: #4dabf7; }"
        +
        ".button:hover { background-color: #4dabf7; color: #ffffff; }" +
        ".footer { text-align: center; padding: 20px; font-size: 12px; color: #777777; }" +
        "@media only screen and (max-width: 600px) { .container { width: 100%; margin: 10px; } .header img { max-width: 120px; } }"
        +
        "</style>" +
        "</head>" +
        "<body>" +
        "<div class='container'>" +
        "<div class='header'>" +
        "<img src='https://storage.googleapis.com/padelo-avatar/logo.jpg' alt='Company Logo'>" +
        "<h1>Password Reset Request</h1>" +
        "</div>" +
        "<div class='content'>" +
        "<p>Hello,</p>" +
        "<p>We received a request to reset your password. Click the button below to reset it:</p>" +
        "<p style='text-align: center;'>" +
        "<a href='" + resetLink + "' class='button'>Reset Your Password</a>" +
        "</p>" +
        "<p>This link will expire in 24 hours. If you didn't request a password reset, please ignore this email.</p>" +
        "<p>Thank you,<br>Padelo</p>" +
        "</div>" +
        "<div class='footer'>" +
        "<p>&copy; 2025 Padelo. All rights reserved.</p>" +
        "</div>" +
        "</div>" +
        "</body>" +
        "</html>";

    // Plain text fallback for email clients that don't support HTML
    String plainTextContent = "Password Reset Request\n\n" +
        "Hello,\n\n" +
        "We received a request to reset your password. Click the link below to reset it:\n" +
        resetLink + "\n\n" +
        "This link will expire in 24 hours. If you didn't request a password reset, please ignore this email.\n\n" +
        "Thank you,\nPadelo Team";

    helper.setText(plainTextContent, htmlContent);
    mailSender.send(message);
  }

  public void createUserBehavior(UserRegister newUser,
      @RequestPart(value = "avatarImage", required = false) MultipartFile avatarImage) throws IOException {
    // This method is intentionally left empty.
    // It can be used to handle user creation behavior if needed.
  }

  @SuppressWarnings("unchecked")
  public List<User> searchUsers(String searchTerm) {
    StoredProcedureQuery query = entityManager.createStoredProcedureQuery("search_user", User.class);
    query.registerStoredProcedureParameter("search_term", String.class, ParameterMode.IN);
    query.setParameter("search_term", searchTerm);
    return query.getResultList();
  }

  public ViewUserProfileResponse getUserProfile(int userId) {
    User user = userRepository.findById(userId).orElse(null);
    if (user == null) {
      throw new RuntimeException("User not found");
    }

    ViewUserProfileResponse response = new ViewUserProfileResponse();
    response.setId(user.getId());
    response.setEmail(user.getEmail());
    response.setPhoneNumber(user.getPhoneNumber());
    response.setProfilePicture(user.getProfilePicture());
    response.setRole(user.getRole());
    response.setFirstName(user.getFirstName());
    response.setLastName(user.getLastName());
    response.setAddress(user.getAddress());
    response.setCreatedAt(user.getCreatedAt());
    response.setDateOfBirth(user.getDateOfBirth());

    // Fetch posts by user
    List<Post> posts = postService.getPostByUserId(userId);

    List<Object> imageUrls = posts.stream()
        .flatMap(post -> {
          try {
            return post.getImageUrlList().stream();
          } catch (Exception e) {
            return List.of().stream();
          }
        })
        .toList();

    response.setImgUrl(imageUrls);
    response.setPosts(posts);
    response.setFriends(friendshipService.getAllFriendsOfUser(userId));

    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var userCheck = userRepository.findByEmail(userMail);

    if (userCheck.getId() == userId) {
      response.setFriendshipStatus(FriendshipStatus.MYSELF);

      List<Friendship> friendships = friendshipRepository.findByUserId(userCheck.getId());
      List<Integer> friendIds = friendships.stream()
          .map(friendship -> friendship.getFriend().getId())
          .toList();
      response.setSentRequestList(userRepository.findByIdIn(friendIds));

      List<Friendship> receivedFriendships = friendshipRepository.findByFriendId(userCheck.getId());
      List<Integer> receivedFriendIds = receivedFriendships.stream()
          .map(friendship -> friendship.getUser().getId())
          .toList();
      response.setReceivedRequestList(userRepository.findByIdIn(receivedFriendIds));
    } else {
      response.setFriendshipStatus(friendshipService.checkFriendshipStatus(userId));

    }

    return response;
  }

  public boolean isUserOnline(int userId) {
    Date threshold = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
    User user = userRepository.findById(userId).orElse(null);
    return user != null && user.getLastSeen() != null && user.getLastSeen().after(threshold);
  }

  public List<User> getOnlineUsers() {
    Date threshold = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
    return userRepository.findOnlineUsers(threshold);
  }

  public boolean areChatRoomUsersOnline(Long chatRoomId) {
    ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId).orElse(null);
    if (chatRoom == null) {
      return false;
    }
    return isUserOnline(chatRoom.getUser1()) && isUserOnline(chatRoom.getUser2());
  }

  public boolean isChatRoomParticipantOnline(int user1, int user2) {
    ChatRoom chatRoom = chatRoomRepository.findByUser1AndUser2(user1, user2);
    if (chatRoom == null) {
      return false;
    }
    return isUserOnline(chatRoom.getUser1()) || isUserOnline(chatRoom.getUser2());
  }

  public User updateProfilePicture(MultipartFile newAvatarImage) throws IOException {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new RuntimeException("User not found");
    }

    if (newAvatarImage != null && !newAvatarImage.isEmpty()) {
      // Generate UUID filename but keep original extension
      String newImgName = UUID.randomUUID().toString();
      String originalFilename = newAvatarImage.getOriginalFilename();
      String fileExtension = "";

      // Extract file extension from original filename
      if (originalFilename != null && originalFilename.contains(".")) {
        fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
      }

      // Create new filename: UUID + original extension
      String newFilename = newImgName + fileExtension;

      // Upload with the new UUID-based filename
      String avatarUrl = googleCloudStorageService.uploadFileWithCustomName(newAvatarImage, newFilename);
      user.setProfilePicture(avatarUrl);
      return userRepository.save(user);
    } else {
      throw new RuntimeException("No image provided");
    }
  }

  public User updatePassword(String oldPassword, String newPassword) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new RuntimeException("User not found");
    }

    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    var isValid = passwordEncoder.matches(oldPassword, user.getPassword());
    if (!isValid) {
      throw new RuntimeException("Invalid old password");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    return userRepository.save(user);
  }

  public User updateHobbies(List<String> hobbies) {
    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);
    if (user == null) {
      throw new RuntimeException("User not found");
    }

    user.setHobbiesList(hobbies);
    return userRepository.save(user);
  }

}
