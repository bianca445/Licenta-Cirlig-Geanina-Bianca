package com.gymapp.backend.dto;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private UserResponseDTO user;
    private String token;
    private String isActive;
}
