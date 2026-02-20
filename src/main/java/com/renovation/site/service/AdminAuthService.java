package com.renovation.site.service;

import com.renovation.site.model.AdminUser;
import com.renovation.site.repository.AdminUserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminAuthService(AdminUserRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    public boolean authenticate(String username, String rawPassword) {
        Optional<AdminUser> user = adminUserRepository.findByUsername(username);
        return user.filter(adminUser -> encoder.matches(rawPassword, adminUser.getPasswordHash())).isPresent();
    }

    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
}
