package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.clientTrainer.*;
import com.gymapp.backend.entity.ClientTrainer;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.WorkoutSession;
import com.gymapp.backend.entity.enums.RequestStatus;
import com.gymapp.backend.entity.enums.UserRole;
import com.gymapp.backend.repository.ClientTrainerRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.repository.WorkoutExerciseRepository;
import com.gymapp.backend.repository.WorkoutSessionRepository;
import com.gymapp.backend.service.ClientTrainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientTrainerServiceImpl implements ClientTrainerService {
    private final UserRepository userRepository;
    private final ClientTrainerRepository clientTrainerRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TrainerResponseDTO> getAllTrainers() {
        return userRepository.findByRole(UserRole.TRAINER).stream()
                .map(trainer -> TrainerResponseDTO.builder()
                        .id(trainer.getId())
                        .firstName(trainer.getFirstName())
                        .lastName(trainer.getLastName())
                        .email(trainer.getEmail())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void sendRequest(UUID clientId, AddTrainerRequestDTO request) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        User trainer = userRepository.findById(request.getTrainerId())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        if (clientTrainerRepository.findByClientId(clientId).isPresent()) {
            throw new RuntimeException("Client already has a pending or active request");
        }

        ClientTrainer requestRelation = ClientTrainer.builder()
                .client(client)
                .trainer(trainer)
                .status(RequestStatus.PENDING)
                .build();

        clientTrainerRepository.save(requestRelation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getPendingRequests(UUID trainerId) {
        return clientTrainerRepository.findByTrainerIdAndStatus(trainerId, RequestStatus.PENDING).stream()
                .map(ct -> ClientResponseDTO.builder()
                        .id(ct.getClient().getId())
                        .firstName(ct.getClient().getFirstName())
                        .lastName(ct.getClient().getLastName())
                        .email(ct.getClient().getEmail())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void handleTrainerDecision(UUID trainerId, UUID clientId, boolean accepted) {
        ClientTrainer relation = clientTrainerRepository.findByClientIdAndTrainerId(clientId, trainerId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (accepted) {
            relation.setStatus(RequestStatus.ACTIVE);
            clientTrainerRepository.save(relation);
        } else {
            clientTrainerRepository.delete(relation);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ClientStatusDTO getClientStatus(UUID clientId) {
        return clientTrainerRepository.findByClientId(clientId)
                .map(ct -> ClientStatusDTO.builder()
                        .status(ct.getStatus())
                        .trainer(ct.getStatus() == RequestStatus.ACTIVE ?
                                TrainerResponseDTO.builder()
                                        .id(ct.getTrainer().getId())
                                        .firstName(ct.getTrainer().getFirstName())
                                        .lastName(ct.getTrainer().getLastName())
                                        .email(ct.getTrainer().getEmail())
                                        .build() : null)
                        .build())
                .orElse(ClientStatusDTO.builder().status(null).trainer(null).build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getActiveClients(UUID trainerId) {
        return clientTrainerRepository.findByTrainerIdAndStatus(trainerId, RequestStatus.ACTIVE).stream()
                .map(ct -> ClientResponseDTO.builder()
                        .id(ct.getClient().getId())
                        .firstName(ct.getClient().getFirstName())
                        .lastName(ct.getClient().getLastName())
                        .email(ct.getClient().getEmail())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientLastSessionSummaryDTO getClientLastSession(UUID trainerId, UUID clientId) {

        ClientTrainer relation = clientTrainerRepository
                .findByClientIdAndTrainerId(clientId, trainerId)
                .orElseThrow(() -> new RuntimeException("Client not assigned to trainer"));

        if (relation.getStatus() != RequestStatus.ACTIVE) {
            throw new RuntimeException("Client is not active");
        }

        WorkoutSession session = workoutSessionRepository
                .findTopByUser_IdOrderByDateDesc(clientId)
                .orElseThrow(() -> new RuntimeException("No sessions found"));

        List<SimpleExerciseDTO> exercises = workoutExerciseRepository
                .findByWorkout_IdAndIsActiveTrue(session.getWorkout().getId())
                .stream()
                .map(we -> SimpleExerciseDTO.builder()
                        .name(we.getExercise().getName())
                        .muscleGroup(we.getExercise().getMuscleGroup())
                        .build())
                .toList();

        return ClientLastSessionSummaryDTO.builder()
                .sessionDate(session.getDate())
                .durationMinutes(session.getDurationMinutes())
                .workoutName(session.getWorkout().getName())
                .exercises(exercises)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerResponseDTO getCurrentTrainer(UUID clientId) {
        return clientTrainerRepository.findByClientId(clientId)
                .filter(ct -> RequestStatus.ACTIVE.equals(ct.getStatus()))
                .map(ct -> TrainerResponseDTO.builder()
                        .id(ct.getTrainer().getId())
                        .firstName(ct.getTrainer().getFirstName())
                        .lastName(ct.getTrainer().getLastName())
                        .email(ct.getTrainer().getEmail())
                        .build())
                .orElse(null);
    }
}
