package com.findora.service;

import com.findora.domain.entity.UserEntity;
import com.findora.domain.enums.Role;
import com.findora.dto.AuthResponse;
import com.findora.dto.LoginRequest;
import com.findora.dto.Mappers;
import com.findora.dto.RegisterRequest;
import com.findora.dto.UserResponse;
import com.findora.exception.ApiException;
import com.findora.repository.UserRepository;
import com.findora.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw ApiException.conflict("Username is already taken");
        }
        if (request.studentId() != null && !request.studentId().isBlank()
                && userRepository.existsByStudentId(request.studentId())) {
            throw ApiException.conflict("Student id is already registered");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setEmail(blankToNull(request.email()));
        user.setPhone(blankToNull(request.phone()));
        user.setStudentId(blankToNull(request.studentId()));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        userRepository.save(user);

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, Mappers.toUserResponse(user));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> ApiException.unauthorized("Invalid username or password"));
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, Mappers.toUserResponse(user));
    }

    public UserResponse currentUser(String username) {
        return Mappers.toUserResponse(requireUser(username));
    }

    public UserEntity requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
