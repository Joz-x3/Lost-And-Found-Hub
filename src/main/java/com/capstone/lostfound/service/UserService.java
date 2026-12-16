package com.capstone.lostfound.service;

import com.capstone.lostfound.entity.User;
import com.capstone.lostfound.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {
        String trimmedName = user.getFullName() != null ? user.getFullName().trim() : "";
        if (trimmedName.length() < 3) {
            throw new RuntimeException("Full name must be at least 3 characters.");
        }
        user.setFullName(trimmedName);

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("An account with this college email already exists.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("STUDENT");
        }
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> findAdmins() {
        return userRepository.findByRole("ADMIN");
    }
}
