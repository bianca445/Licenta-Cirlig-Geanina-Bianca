package com.gymapp.backend.controller;

import com.gymapp.backend.dto.SubscriptionPurchaseResponse;
import com.gymapp.backend.dto.SubscriptionRequestDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.PaymentMethod;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;

    @PostMapping("/purchase")
    public ResponseEntity<SubscriptionPurchaseResponse> purchaseSubscription(Authentication authentication, @RequestBody SubscriptionRequestDTO request){

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String result = subscriptionService.createSubscription(user.getId(), request);

        SubscriptionPurchaseResponse response;

        if (request.getPaymentMethod() == PaymentMethod.CASH) {
            response = SubscriptionPurchaseResponse.builder()
                    .status("PENDING_CASH")
                    .message("Subscription created. Please pay at the reception.")
                    .build();
        } else {
            response = SubscriptionPurchaseResponse.builder()
                    .status("PENDING_STRIPE")
                    .clientSecret(result)
                    .message("Proceed with Stripe payment")
                    .build();
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<SubscriptionResponseDTO> getMySubscription(Authentication authentication) {
        UUID userId = getUserIdFromAuth(authentication);
        return ResponseEntity.ok(subscriptionService.getActiveSubscription(userId));
    }

    private UUID getUserIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User subscription not found"))
                .getId();
    }
}
