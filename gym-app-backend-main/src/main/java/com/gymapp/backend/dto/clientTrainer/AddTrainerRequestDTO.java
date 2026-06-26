package com.gymapp.backend.dto.clientTrainer;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddTrainerRequestDTO {
    private UUID trainerId;
}
