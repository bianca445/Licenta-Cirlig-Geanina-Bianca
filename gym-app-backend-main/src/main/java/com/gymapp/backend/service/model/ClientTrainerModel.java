package com.gymapp.backend.service.model;

import com.gymapp.backend.entity.enums.RequestStatus;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientTrainerModel {
    private Long id;
    private UUID trainerId;
    private UUID clientId;
    private RequestStatus status;
}
