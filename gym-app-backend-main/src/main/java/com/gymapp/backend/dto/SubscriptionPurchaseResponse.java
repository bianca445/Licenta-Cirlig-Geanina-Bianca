package com.gymapp.backend.dto;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPurchaseResponse {
    private String status;
    private String clientSecret;
    private String message;
}
