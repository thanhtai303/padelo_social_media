package com.example.padelo.services;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.padelo.dtos.NotificationRequestDto;
import com.example.padelo.entities.Post;
import com.example.padelo.entities.User;
import com.example.padelo.repositories.PostRepository;
import com.example.padelo.repositories.UserRepository;

@Service
public class AdminServices {

    @Autowired
    UserRepository userRepository;

    public boolean isAdmin() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        return user != null && user.getRole().equals("ADMIN");
    }

    public long getTotalUsers() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view total users.");
        }
        return userRepository.count();
    }

    public long getTotalActiveUsers() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view total active users.");
        }
        return userRepository.countByEnabledTrue();
    }

    public long getTotalInactiveUsers() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view total inactive users.");
        }
        return userRepository.count() - userRepository.countByEnabledTrue();
    }

    public List<User> getAllUsers() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view all users.");
        }
        return userRepository.findAll();
    }

    public User getUserById(int userId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view user details.");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    public void deleteUserById(int userId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can delete users.");
        }
        userRepository.deleteById(userId);
    }

    public void enableUser(int userId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can enable users.");
        }
        User user = getUserById(userId);
        user.setEnabled(true);
        userRepository.save(user);
    }

    public void disableUser(int userId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can disable users.");
        }
        User user = getUserById(userId);
        user.setEnabled(false);
        userRepository.save(user);
    }

    public void updateUser(User user) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can update users.");
        }
        if (!userRepository.existsById(user.getId())) {
            throw new RuntimeException("User not found with id: " + user.getId());
        }
        userRepository.save(user);
    }

    public User createUser(User user) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can create users.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }
        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists: " + user.getPhoneNumber());
        }
        return userRepository.save(user);
    }

    @Autowired
    PostRepository postRepository;

    @Autowired
    NotificationService notificationService;

    public List<Post> getAllPosts() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view all posts.");
        }
        return postRepository.findAll();
    }

    public Post getPostById(int postId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view post details.");
        }
        return postRepository.findById(String.valueOf(postId))
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));
    }

    public void deletePostById(int postId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can delete posts.");
        }
        postRepository.deleteById(String.valueOf(postId));
    }

    public void approvePost(int postId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can approve posts.");
        }
        Post post = getPostById(postId);
        post.setApproved(true);
        NotificationRequestDto notification = new NotificationRequestDto();
        notification.setSenderId(18);
        notification.setReceiverId(userRepository.findById(post.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found for post: " + postId)).getId());
        notification.setMessage("Your post has been approved.");
        notification.setTarget(userRepository.findById(post.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found for post: " + postId)).getNotificationToken());
        notification.setPostId(postId);

        notificationService.approvePostNotification(notification);
        postRepository.save(post);
    }

    public void rejectPost(int postId) {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can reject posts.");
        }
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        Post post = getPostById(postId);
        NotificationRequestDto notification = new NotificationRequestDto();
        notification.setSenderId(user.getId());
        notification.setReceiverId(userRepository.findById(post.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found for post: " + postId)).getId());
        notification.setMessage("After review, your post has been rejected and deleted!");
        notification.setTarget(userRepository.findById(post.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found for post: " + postId)).getNotificationToken());
        notification.setPostId(postId);

        notificationService.approvePostNotification(notification);
        postRepository.delete(post);
    }

    public HashMap<String, Integer> getTotalCreatedPostPerHour() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view post statistics.");
        }
        List<Post> posts = postRepository.findAll();
        HashMap<String, Integer> postCountPerHour = new HashMap<>();

        for (Post post : posts) {
            String hour = post.getTimestamp().getHour() + ":00";
            postCountPerHour.put(hour, postCountPerHour.getOrDefault(hour, 0) + 1);
        }

        return postCountPerHour;
    }

    public HashMap<String, Integer> getTotalCreatedPostPerDay() {
        if (!isAdmin()) {
            throw new RuntimeException("Access denied: Only admins can view post statistics.");
        }
        List<Post> posts = postRepository.findAll();
        HashMap<String, Integer> postCountPerDay = new HashMap<>();

        for (Post post : posts) {
            String day = post.getTimestamp().toLocalDate().toString();
            postCountPerDay.put(day, postCountPerDay.getOrDefault(day, 0) + 1);
        }

        return postCountPerDay;
    }

}
