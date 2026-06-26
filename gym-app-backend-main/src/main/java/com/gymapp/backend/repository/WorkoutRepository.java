package com.gymapp.backend.repository;

import com.gymapp.backend.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    List<Workout> findByUser_IdAndIsActiveTrue(UUID userId);
}

