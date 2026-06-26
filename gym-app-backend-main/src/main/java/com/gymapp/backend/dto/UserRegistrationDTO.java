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
public class UserRegistrationDTO {
    @NotBlank(message = "first name can not be blank")
    private String firstName;

    @NotBlank(message = "last name can not be blank")
    private String lastName;

    @NotBlank(message = "email must not be blank")
    @Email(message = "email not valid")
    private String email;

    @NotBlank(message = "password can not be blank")
    @Size(min = 8, message = "password must be at least 6 characters")
    private String password;

    @NotBlank(message = "must confirm password")
    private String confirmPassword;
}
