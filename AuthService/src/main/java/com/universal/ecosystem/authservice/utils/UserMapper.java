package com.universal.ecosystem.authservice.utils;

import com.universal.ecosystem.authservice.model.dto.RegisterRequestDto;
import com.universal.ecosystem.authservice.model.entity.Users;
import com.universal.ecosystem.authservice.model.enums.UserRole;
import com.universal.ecosystem.authservice.model.enums.UserStatus;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UserMapper {

    public Users convertToUsers(RegisterRequestDto dto, UserStatus userStatus, UserRole userRole) {
        return Users.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .status(userStatus)
                .role(userRole)
                .build();
    }
}
