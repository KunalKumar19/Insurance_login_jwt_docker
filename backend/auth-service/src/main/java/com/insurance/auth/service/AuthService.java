package com.insurance.auth.service;

import com.insurance.auth.dto.AuthResponse;
import com.insurance.auth.dto.LoginRequest;
import com.insurance.auth.dto.RegisterRequest;
import com.insurance.auth.entity.User;
import com.insurance.auth.repository.UserRepository;
import com.insurance.auth.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;
        private final AuthenticationManager authenticationManager;

        public AuthResponse register(RegisterRequest request) {
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                        return AuthResponse.builder()
                                        .message("Email already registered")
                                        .build();
                }

                if (request.getRole() == com.insurance.auth.entity.Role.ADMIN) {
                        return AuthResponse.builder()
                                        .message("Direct admin registration not allowed")
                                        .build();
                }

                User user = User.builder()
                                .name(request.getName())
                                .email(request.getEmail())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .role(request.getRole())
                                .build();

                userRepository.save(user);

                return AuthResponse.builder()
                                .message("User registered successfully")
                                .build();
        }

        public AuthResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow();

                java.util.Map<String, Object> claims = new java.util.HashMap<>();
                claims.put("role", user.getRole().name());
                claims.put("userId", user.getId());

                String jwtToken = jwtUtils.generateToken(claims,
                                org.springframework.security.core.userdetails.User.builder()
                                                .username(user.getEmail())
                                                .password(user.getPassword())
                                                .authorities("ROLE_" + user.getRole().name())
                                                .build());

                // Persist the token to the database
                user.setLastToken(jwtToken);
                userRepository.save(user);

                return AuthResponse.builder()
                                .token(jwtToken)
                                .userId(user.getId())
                                .role(user.getRole())
                                .message("Login successful")
                                .build();
        }
}
