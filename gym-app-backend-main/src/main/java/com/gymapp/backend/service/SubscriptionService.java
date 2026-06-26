package com.gymapp.backend.service;

import com.gymapp.backend.dto.AdminSubscriptionDTO;
import com.gymapp.backend.dto.SubscriptionRequestDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.stripe.model.Event;

import java.util.List;
import java.util.UUID;

public interface SubscriptionService {
    String createSubscription(UUID userId, SubscriptionRequestDTO request);
    SubscriptionResponseDTO getActiveSubscription(UUID userId);
    void handleStripeEvent(Event event);
    List<AdminSubscriptionDTO> getAllAdminSubscriptions(SubscriptionStatus status);
    void approveCashPayment(UUID subscriptionId);
    void deleteSubscription(UUID subscriptionId);
}
