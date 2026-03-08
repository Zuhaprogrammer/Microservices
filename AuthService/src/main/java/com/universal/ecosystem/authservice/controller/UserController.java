package com.universal.ecosystem.authservice.controller;

import com.universal.ecosystem.authservice.custom_annotation.CurrentUser;
import com.universal.ecosystem.authservice.model.dto.UserMeResponseDto;
import com.universal.ecosystem.authservice.model.principal.CustomUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    @GetMapping("/me")
    public UserMeResponseDto me(@CurrentUser CustomUserPrincipal user) {
        return UserMeResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}
