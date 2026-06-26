package com.gymapp.backend.service.model;

import com.gymapp.backend.entity.enums.PaymentMethod;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.entity.enums.SubscriptionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionModel {
    private UUID id;
    private UUID userId;
    private SubscriptionType type;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal price;
    private SubscriptionStatus status;
    private PaymentMethod paymentMethod;
    private String transactionId;
}
