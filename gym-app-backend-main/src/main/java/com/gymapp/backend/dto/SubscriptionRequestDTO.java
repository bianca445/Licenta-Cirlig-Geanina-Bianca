package com.gymapp.backend.dto;

import com.gymapp.backend.entity.enums.PaymentMethod;
import com.gymapp.backend.entity.enums.SubscriptionType;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequestDTO {
    private SubscriptionType type;
    private PaymentMethod paymentMethod;
}
