package com.universal.ecosystem.authservice.model.dto;

import com.universal.ecosystem.authservice.model.enums.UserRole;
import com.universal.ecosystem.authservice.model.enums.UserStatus;
import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserMeResponseDto {
    private UUID id;
    private String username;
    private String email;
    private UserRole role;
    private UserStatus status;
}
