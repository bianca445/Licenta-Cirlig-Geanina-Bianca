package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.workout.StartSessionRequestDTO;
import com.gymapp.backend.dto.workout.WorkoutSessionResponseDTO;
import com.gymapp.backend.entity.WorkoutSession;
import com.gymapp.backend.service.model.WorkoutSessionModel;

import java.util.UUID;

public interface WorkoutSessionMapper {
    WorkoutSession toEntity(WorkoutSessionModel model);
    WorkoutSessionModel toModel(WorkoutSession entity);
    WorkoutSessionModel fromStartRequest(StartSessionRequestDTO dto, UUID userId);
    WorkoutSessionResponseDTO toResponseDTO(WorkoutSessionModel model);
}
