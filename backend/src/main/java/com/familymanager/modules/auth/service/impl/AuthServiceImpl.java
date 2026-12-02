
package com.familymanager.modules.auth.service.impl;

import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.UnauthorizedException;
import com.familymanager.modules.auth.dto.request.LoginRequest;
import com.familymanager.modules.auth.dto.request.RegisterRequest;
import com.familymanager.modules.auth.dto.response.AuthResponse;
import com.familymanager.modules.auth.mapper.AuthMapper;
import com.familymanager.modules.auth.service.AuthService;
import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.repository.UserRepository;
import com.familymanager.security.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final long expirationMs;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuthMapper authMapper,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.authMapper = authMapper;
        this.expirationMs = expirationMs;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException(
                    "An account with this email already exists"
            );
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password())
        );

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(
                savedUser.getEmail()
        );

        return new AuthResponse(
                token,
                "Bearer",
                expirationMs / 1000,
                authMapper.toUserResponse(savedUser)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.email());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.password()
                    )
            );
        } catch (AuthenticationException exception) {
            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException(
                        "Invalid email or password"
                ));

        if (!user.isActive()) {
            throw new UnauthorizedException(
                    "This account has been deactivated"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                expirationMs / 1000,
                authMapper.toUserResponse(user)
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
