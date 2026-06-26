package com.gymapp.backend.service;

import com.gymapp.backend.dto.workout.*;

import java.util.List;
import java.util.UUID;

public interface WorkoutService {
    void createWorkout(CreateWorkoutRequestDTO dto);
    List<WorkoutResponseDTO> getUserWorkouts(UUID userId);
    WorkoutResponseDTO editWorkoutExercise(EditWorkoutRequestDTO dto);
    void deleteWorkout(Long workoutId);
    List<ExerciseSearchResultDTO> searchExercises(ExerciseSelectionDTO dto);
}
