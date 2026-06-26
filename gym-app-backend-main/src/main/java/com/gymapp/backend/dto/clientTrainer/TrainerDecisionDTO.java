package com.gymapp.backend.dto.clientTrainer;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrainerDecisionDTO {
    private UUID clientId;
    private boolean accepted;
}

