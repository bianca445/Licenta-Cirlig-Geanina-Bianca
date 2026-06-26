package com.gymapp.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    private String firstName;
    private String lastName;
    @Email
    private String email;
    @NotBlank
    @Size(min = 8)
    private String currentPassword;

    private String newPassword;
    private String confirmNewPassword;
}
