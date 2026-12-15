package com.example.kintai_hub.service;

import com.example.kintai_hub.entity.Role;
import com.example.kintai_hub.entity.User;
import com.example.kintai_hub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ユーザーの業務の処理
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ユーザーを作る（パスワードは、ハッシュにしてから保存する）
    @Transactional
    public User create(String username, String rawPassword,
            String displayName, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }
}
