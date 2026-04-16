package com.example.cytechec.service;

import org.springframework.stereotype.Service;

import com.example.cytechec.entity.User;
import com.example.cytechec.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * メールアドレスからユーザーを取得
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * メールアドレスが既に存在するか確認
     */
    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email) != null;
    }
}