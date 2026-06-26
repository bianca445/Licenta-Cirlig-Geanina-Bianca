package com.gymapp.backend.dto;

import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.entity.enums.SubscriptionType;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponseDTO {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private SubscriptionStatus status;
    private SubscriptionType type;

    public SubscriptionResponseDTO(String none) {
    }
}
