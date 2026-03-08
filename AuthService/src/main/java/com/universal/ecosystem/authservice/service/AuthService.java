package com.universal.ecosystem.authservice.service;

import com.universal.ecosystem.authservice.exceptions.EntityAlreadyExistsException;
import com.universal.ecosystem.authservice.exceptions.EntityNotFoundException;
import com.universal.ecosystem.authservice.model.dto.LoginRequestDto;
import com.universal.ecosystem.authservice.model.dto.LoginResponseDto;
import com.universal.ecosystem.authservice.model.dto.RefreshTokenRequestDto;
import com.universal.ecosystem.authservice.model.dto.RegisterRequestDto;
import com.universal.ecosystem.authservice.model.entity.Users;
import com.universal.ecosystem.authservice.model.enums.UserRole;
import com.universal.ecosystem.authservice.model.enums.UserStatus;
import com.universal.ecosystem.authservice.repository.UserRepository;
import com.universal.ecosystem.authservice.service.jwt.JwtService;
import com.universal.ecosystem.authservice.service.jwt.RefreshTokenService;
import com.universal.ecosystem.authservice.service.jwt.TokenBlacklistService;
import com.universal.ecosystem.authservice.utils.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;

    public ResponseEntity<String> registerUser(RegisterRequestDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new EntityAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EntityAlreadyExistsException("Email already exists");
        }

        dto.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
        userRepository.save(UserMapper.convertToUsers(dto, UserStatus.ACTIVE, UserRole.USER));
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    public ResponseEntity<LoginResponseDto> login(LoginRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );
        Users user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("Username not found"));

        String accessToken = jwtService.generateToken(user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());
        refreshTokenService.save(refreshToken, user.getUsername());
        return ResponseEntity.ok(new LoginResponseDto(accessToken, refreshToken));
    }

    public ResponseEntity<LoginResponseDto> refreshToken(RefreshTokenRequestDto dto) {
        String oldRefreshToken = dto.getRefreshToken();

        if (!jwtService.isTokenValid(oldRefreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        if (!refreshTokenService.isValid(oldRefreshToken)) {
            throw new RuntimeException("Refresh token not found or revoked");
        }

        String usernameFromRedis = refreshTokenService.getUsername(oldRefreshToken);
        String usernameFromToken = jwtService.extractUsername(oldRefreshToken);

        if (usernameFromRedis == null || !usernameFromRedis.equals(usernameFromToken)) {
            throw new RuntimeException("Refresh token is invalid");
        }

        String newAccessToken = jwtService.generateToken(usernameFromToken);
        String newRefreshToken = jwtService.generateRefreshToken(usernameFromToken);
        refreshTokenService.rotate(oldRefreshToken, newRefreshToken, usernameFromToken);
        return ResponseEntity.ok(new LoginResponseDto(newAccessToken, newRefreshToken));
    }

    public ResponseEntity<String> logout(String accessToken, RefreshTokenRequestDto dto) {
        refreshTokenService.delete(dto.getRefreshToken());

        if (accessToken != null && !accessToken.isBlank()) {
            Duration ttl = jwtService.getRemainingValidity(accessToken);
            tokenBlacklistService.blacklist(accessToken, ttl);
        }
        return ResponseEntity.status(HttpStatus.OK).body("Logged out successfully");
    }
}
