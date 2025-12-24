package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean isFirstUser() {
        return userRepository.count() == 0;
    }

    public User registerUser(String username, String rawPassword, boolean isAdmin) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // CRITICAL: Hash the password before storing
        String hashedPassword = passwordEncoder.encode(rawPassword);
        String roles = isAdmin ? "ADMIN,USER" : "USER";
        
        User user = new User(username, hashedPassword, roles);
        return userRepository.save(user);
    }

    public User registerFirstAdmin(String username, String rawPassword) {
        if (!isFirstUser()) {
            throw new IllegalStateException("First user already exists");
        }
        return registerUser(username, rawPassword, true);
    }
}