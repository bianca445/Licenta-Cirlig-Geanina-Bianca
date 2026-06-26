package com.gymapp.backend.controller;

import com.gymapp.backend.dto.clientTrainer.*;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.ClientTrainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/client-trainer")
@RequiredArgsConstructor
public class ClientTrainerController {
    private final ClientTrainerService clientTrainerService;
    private final UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    @GetMapping("/trainers")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<List<TrainerResponseDTO>> getAllTrainers() {
        return ResponseEntity.ok(clientTrainerService.getAllTrainers());
    }

    @PostMapping("/client-request")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<String> sendRequest(@RequestBody AddTrainerRequestDTO request) {
        User client = getAuthenticatedUser();
        clientTrainerService.sendRequest(client.getId(), request);
        return ResponseEntity.ok("Request sent successfully");
    }

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<ClientStatusDTO> getClientStatus() {
        User client = getAuthenticatedUser();
        return ResponseEntity.ok(clientTrainerService.getClientStatus(client.getId()));
    }

    @GetMapping("/trainer-requests")
    @PreAuthorize("hasAuthority('ROLE_TRAINER')")
    public ResponseEntity<List<ClientResponseDTO>> getPendingRequests() {
        User trainer = getAuthenticatedUser();
        return ResponseEntity.ok(clientTrainerService.getPendingRequests(trainer.getId()));
    }

    @PostMapping("/decision")
    @PreAuthorize("hasAuthority('ROLE_TRAINER')")
    public ResponseEntity<String> handleDecision(@RequestBody TrainerDecisionDTO decision) {
        User trainer = getAuthenticatedUser();
        clientTrainerService.handleTrainerDecision(trainer.getId(), decision.getClientId(), decision.isAccepted());
        return ResponseEntity.ok("Decision processed successfully");
    }

    @GetMapping("/active-clients")
    @PreAuthorize("hasAuthority('ROLE_TRAINER')")
    public ResponseEntity<List<ClientResponseDTO>> getActiveClients() {
        User trainer = getAuthenticatedUser();
        return ResponseEntity.ok(clientTrainerService.getActiveClients(trainer.getId()));
    }

    @GetMapping("/my-trainer")
    @PreAuthorize("hasAuthority('ROLE_CLIENT')")
    public ResponseEntity<TrainerResponseDTO> getCurrentTrainer() {
        User client = getAuthenticatedUser();
        return ResponseEntity.ok(clientTrainerService.getCurrentTrainer(client.getId()));
    }

    @GetMapping("/client/{clientId}/last-session")
    @PreAuthorize("hasAuthority('ROLE_TRAINER')")
    public ResponseEntity<ClientLastSessionSummaryDTO> getClientLastSession(@PathVariable UUID clientId) {
        User trainer = getAuthenticatedUser();
        return ResponseEntity.ok(
                clientTrainerService.getClientLastSession(trainer.getId(), clientId)
        );
    }
}
