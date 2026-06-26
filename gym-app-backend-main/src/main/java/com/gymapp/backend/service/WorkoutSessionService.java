package com.gymapp.backend.service;

import com.gymapp.backend.dto.MessageResponse;
import com.gymapp.backend.dto.workout.FinishSessionRequestDTO;
import com.gymapp.backend.dto.workout.StartSessionRequestDTO;
import com.gymapp.backend.dto.workout.StartWorkoutSessionResponseDTO;
import com.gymapp.backend.dto.workout.WorkoutSessionResponseDTO;

public interface WorkoutSessionService {
    StartWorkoutSessionResponseDTO startSession(StartSessionRequestDTO dto);
    WorkoutSessionResponseDTO finishSession(FinishSessionRequestDTO dto);
}
