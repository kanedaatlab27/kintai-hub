package com.example.kintai_hub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // ログインと権限の設定
public class SecurityConfig {

    // パスワードを BCrypt でハッシュにする道具（Bean にする）
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // どの URL に誰が入れるか・ログイン・ログアウトの設定
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        // ① URL ごとのルール（上から順に当てはめる）
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**").permitAll()
                .requestMatchers("/attendance/*/approve", "/admin/**")
                .hasRole("ADMIN")
                .anyRequest().authenticated());
        // ② ログインの画面と、ログインした後に開くページ
        http.formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/attendance", true)
                .permitAll());
        // ③ ログアウトした後に開くページ
        http.logout(logout -> logout
                .logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
