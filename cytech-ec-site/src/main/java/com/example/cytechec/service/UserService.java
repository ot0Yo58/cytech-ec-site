package com.example.cytechec.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.cytechec.dto.UserRegisterForm;
import com.example.cytechec.entity.User;
import com.example.cytechec.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * ユーザー保存
     */
    public User save(User user) {
        return userRepository.save(user);
    }

    /**
     * 新規登録フォームからユーザーを作成して保存
     */
    public User register(UserRegisterForm form) {
        User user = new User();
        user.setUserName(form.getUserName());
        user.setUserNameKana(form.getUserNameKana());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setUserAddress(form.getUserAddress());
        user.setPassword(passwordEncoder.encode(form.getPassword()));

        return userRepository.save(user);
    }

    /**
     * ID検索
     */
    public User findById(Integer id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    /**
     * メールアドレスで検索
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}