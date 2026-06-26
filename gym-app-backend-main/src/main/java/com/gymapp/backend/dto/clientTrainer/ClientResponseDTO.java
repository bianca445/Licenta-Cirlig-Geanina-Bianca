package com.gymapp.backend.dto.clientTrainer;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseDTO {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
}
