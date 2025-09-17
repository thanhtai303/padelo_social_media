package com.example.padelo.configuration;

import com.example.padelo.entities.User;
import com.example.padelo.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;

@Component
public class UserActivityInterceptor implements HandlerInterceptor {

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            int userId = extractUserId(authentication);
            userRepository.findById(userId).ifPresent(user -> {
                user.setLastSeen(new Date());
                userRepository.save(user);
            });
        }
        return true;
    }

    private int extractUserId(Authentication authentication) {
        // Adjust based on your authentication setup (e.g., Spring Security, JWT)
        // Example: Assuming the principal is the email, look up the user ID
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        return user != null ? user.getId() : -1; // Handle invalid user case
    }
}
