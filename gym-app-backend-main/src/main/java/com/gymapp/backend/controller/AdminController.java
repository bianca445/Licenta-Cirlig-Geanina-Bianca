package com.gymapp.backend.controller;

import com.gymapp.backend.dto.AdminSubscriptionDTO;
import com.gymapp.backend.dto.SubscriptionResponseDTO;
import com.gymapp.backend.dto.UserResponseDTO;
import com.gymapp.backend.entity.enums.SubscriptionStatus;
import com.gymapp.backend.service.SubscriptionService;
import com.gymapp.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final SubscriptionService subscriptionService;
    private final UserService userService;

    @GetMapping("/subscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminSubscriptionDTO>> getAllSubscriptions(@RequestParam(required = false) SubscriptionStatus status) {
        return ResponseEntity.ok(subscriptionService.getAllAdminSubscriptions(status));
    }

    @DeleteMapping("/subscriptions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteSubscription(@PathVariable UUID id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.ok("Subscription deleted");
    }

    @PostMapping("/subscriptions/{id}/approve-cash")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> approveCashPayment(@PathVariable UUID id) {
        subscriptionService.approveCashPayment(id);
        return ResponseEntity.ok("Cash payment approved");
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/users/{id}/promote-to-trainer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> promoteToTrainer(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.promoteToTrainer(id));
    }

    @GetMapping("/users/no-subscription")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getUsersWithoutSubscription() {
        return ResponseEntity.ok(userService.getAllUsersWithoutSubscription());
    }

    @GetMapping("/users/trainers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getTrainers() {
        return ResponseEntity.ok(userService.getTrainers());
    }
}
