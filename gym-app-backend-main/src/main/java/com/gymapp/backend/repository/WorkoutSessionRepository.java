package com.gymapp.backend.repository;

import com.gymapp.backend.entity.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    Optional<WorkoutSession> findByUser_IdAndDurationMinutes(UUID userId, Integer durationMinutes);
    Optional<WorkoutSession> findTopByWorkout_IdAndUser_IdAndIdNotOrderByDateDesc(Long workoutId, UUID userId, Long currentSessionId);
    Optional<WorkoutSession> findTopByUser_IdOrderByDateDesc(UUID userId);

}
