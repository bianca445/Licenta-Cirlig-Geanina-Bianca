package com.gymapp.backend.service;

import com.gymapp.backend.dto.clientTrainer.*;

import java.util.List;
import java.util.UUID;

public interface ClientTrainerService {
    List<TrainerResponseDTO> getAllTrainers();
    void sendRequest(UUID clientId, AddTrainerRequestDTO request);
    List<ClientResponseDTO> getPendingRequests(UUID trainerId);
    void handleTrainerDecision(UUID trainerId, UUID clientId, boolean accepted);
    TrainerResponseDTO getCurrentTrainer(UUID clientId);
    ClientStatusDTO getClientStatus(UUID clientId);
    List<ClientResponseDTO> getActiveClients(UUID trainerId);
    ClientLastSessionSummaryDTO getClientLastSession(UUID trainerId, UUID clientId);
}
