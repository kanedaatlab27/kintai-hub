package com.example.kintai_hub.service;

import com.example.kintai_hub.entity.User;
import com.example.kintai_hub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ログインのときに Spring Security が呼び、ユーザーの情報を渡す
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        // users のテーブルから、ログイン ID が同じユーザーを探す
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        // Spring Security の User（UserDetails）に詰め替えて返す
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword()) // ハッシュのまま渡す
                .roles(user.getRole().name()) // ROLE_ADMIN などになる
                .disabled(!user.isEnabled())  // 無効ならログインできない
                .build();
    }
}
