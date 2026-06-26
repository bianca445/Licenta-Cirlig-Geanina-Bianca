package com.gymapp.backend.dto;

import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.entity.enums.SubscriptionType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminSubscriptionDTO {
    private UUID id;
    private UUID userId;
    private String userEmail;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private SubscriptionStatus status;
    private SubscriptionType type;
    private String paymentMethod;
    private String userName;
}
