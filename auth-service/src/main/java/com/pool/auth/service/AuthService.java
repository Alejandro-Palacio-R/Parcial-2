package com.pool.auth.service;

import com.pool.auth.domain.AppUser;
import com.pool.auth.domain.Role;
import com.pool.auth.dto.AuthRequest;
import com.pool.auth.dto.AuthResponse;
import com.pool.auth.dto.RegisterRequest;
import com.pool.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        validateCredentials(request.email(), request.password());
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        AppUser user = users.save(new AppUser(
                email,
                passwordEncoder.encode(request.password()),
                Role.USER
        ));
        return responseFor(user);
    }

    public AuthResponse login(AuthRequest request) {
        AppUser user = users.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return responseFor(user);
    }

    private AuthResponse responseFor(AppUser user) {
        return new AuthResponse(jwtService.createToken(user), user.getId(), user.getEmail(), user.getRole().name());
    }

    private void validateCredentials(String email, String password) {
        if (email == null || !email.contains("@") || password == null || password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password with at least 6 characters are required");
        }
    }
}
