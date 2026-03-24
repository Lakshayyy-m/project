package com.example.project.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.project.entity.Role;
import com.example.project.entity.UserEntity;
import com.example.project.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserEntity register(String name, String email, String rawPassword) {
        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already in use");
        }
        UserEntity user = new UserEntity(name, email, passwordEncoder.encode(rawPassword), Role.CUSTOMER);
        return userRepository.save(user);
    }

    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public UserEntity findById(Long id) {
        return userRepository.findById(id);
    }
}
