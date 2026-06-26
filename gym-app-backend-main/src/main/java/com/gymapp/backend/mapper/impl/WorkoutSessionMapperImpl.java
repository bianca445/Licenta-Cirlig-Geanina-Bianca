package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.workout.StartSessionRequestDTO;
import com.gymapp.backend.dto.workout.WorkoutSessionResponseDTO;
import com.gymapp.backend.entity.WorkoutSession;
import com.gymapp.backend.mapper.WorkoutSessionMapper;
import com.gymapp.backend.service.model.WorkoutSessionModel;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class WorkoutSessionMapperImpl implements WorkoutSessionMapper {
    @Override
    public WorkoutSession toEntity(WorkoutSessionModel model) {
        if (model == null) return null;
        return WorkoutSession.builder()
                .id(model.getId())
                .date(model.getDate())
                .durationMinutes(model.getDurationMinutes())
                .build();    }

    @Override
    public WorkoutSessionModel toModel(WorkoutSession entity) {
        if (entity == null) return null;
        return WorkoutSessionModel.builder()
                .id(entity.getId())
                .workoutId(entity.getWorkout().getId())
                .userId(entity.getUser().getId())
                .date(entity.getDate())
                .durationMinutes(entity.getDurationMinutes())
                .build();
    }

    @Override
    public WorkoutSessionModel fromStartRequest(StartSessionRequestDTO dto, UUID userId) {
        if (dto == null) return null;
        return WorkoutSessionModel.builder()
                .workoutId(dto.getWorkoutId())
                .userId(userId)
                .durationMinutes(0)
                .build();
    }

    @Override
    public WorkoutSessionResponseDTO toResponseDTO(WorkoutSessionModel model) {
        if (model == null) return null;
        return WorkoutSessionResponseDTO.builder()
                .id(model.getId())
                .workoutId(model.getWorkoutId())
                .date(model.getDate())
                .durationMinutes(model.getDurationMinutes())
                .build();
    }
}
