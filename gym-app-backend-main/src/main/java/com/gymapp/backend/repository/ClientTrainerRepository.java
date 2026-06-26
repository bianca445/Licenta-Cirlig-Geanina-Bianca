package com.gymapp.backend.repository;

import com.gymapp.backend.entity.ClientTrainer;
import com.gymapp.backend.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientTrainerRepository extends JpaRepository<ClientTrainer, Long> {
    Optional<ClientTrainer> findByClientIdAndTrainerId(UUID clientId, UUID trainerId);
    List<ClientTrainer> findByTrainerIdAndStatus(UUID trainerId, RequestStatus status);
    Optional<ClientTrainer> findByClientId(UUID clientId);
}
