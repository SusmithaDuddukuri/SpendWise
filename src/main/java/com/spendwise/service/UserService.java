package com.spendwise.service;

import com.spendwise.dto.ProfileUpdateRequest;
import com.spendwise.dto.RegisterRequest;
import com.spendwise.entity.Role;
import com.spendwise.entity.User;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;

    @Transactional
    public User register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName() != null && !req.getFullName().isBlank() ? req.getFullName() : req.getUsername())
                .role(Role.ROLE_USER)
                .currency("INR")
                .enabled(true)
                .build();
        user = userRepository.save(user);
        categoryService.seedDefaults(user);
        return user;
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public User updateProfile(String username, ProfileUpdateRequest req) {
        User user = findByUsername(username);
        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getCurrency() != null) user.setCurrency(req.getCurrency());
        if (req.getMonthlyIncomeGoal() != null) user.setMonthlyIncomeGoal(req.getMonthlyIncomeGoal());
        return userRepository.save(user);
    }

    @Transactional
    public void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLastLoginAt(LocalDateTime.now());
            userRepository.save(u);
        });
    }
}
