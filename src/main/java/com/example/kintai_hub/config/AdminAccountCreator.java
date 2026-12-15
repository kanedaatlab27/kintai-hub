package com.example.kintai_hub.config;

import com.example.kintai_hub.entity.Role;
import com.example.kintai_hub.repository.UserRepository;
import com.example.kintai_hub.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod") // 本番だけ：管理者がいないときに、管理者を作る
public class AdminAccountCreator implements ApplicationRunner {

    private final UserService userService;
    private final UserRepository userRepository;
    private final String adminPassword;

    // ADMIN_PASSWORD がないと、起動のときにエラーで止まる
    public AdminAccountCreator(UserService userService,
            UserRepository userRepository,
            @Value("${ADMIN_PASSWORD}") String adminPassword) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return; // 管理者がいるときは、何もしない
        }
        userService.create("admin", adminPassword, "管理者", Role.ADMIN);
    }
}
