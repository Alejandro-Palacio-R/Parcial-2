package com.pool.auth.config;

import com.pool.auth.domain.AppUser;
import com.pool.auth.domain.Role;
import com.pool.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByEmail("admin@pool.com")) {
                users.save(new AppUser("admin@pool.com", encoder.encode("admin123"), Role.ADMIN));
            }
            if (!users.existsByEmail("user@pool.com")) {
                users.save(new AppUser("user@pool.com", encoder.encode("user123"), Role.USER));
            }
        };
    }
}
