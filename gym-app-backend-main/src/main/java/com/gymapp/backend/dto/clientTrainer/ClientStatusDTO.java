package com.gymapp.backend.dto.clientTrainer;

import com.gymapp.backend.entity.enums.RequestStatus;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientStatusDTO {
    private TrainerResponseDTO trainer;
    private RequestStatus status;
}
