package com.gymapp.backend.repository;

import com.gymapp.backend.entity.WorkoutExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, Long> {
    List<WorkoutExercise> findByWorkout_IdAndIsActiveTrue(Long workoutId);
    Optional<WorkoutExercise> findByWorkout_IdAndExercise_Id(Long workoutId, Long exerciseId);
    long countByWorkout_IdAndIsActiveTrue(Long workoutId);
}
