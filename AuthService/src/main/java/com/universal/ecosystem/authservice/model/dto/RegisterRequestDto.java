package com.universal.ecosystem.authservice.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RegisterRequestDto {
    @NotBlank(message = "Username can not be empty")
    private String username;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email can not be empty")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
