package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.workout.CreateWorkoutRequestDTO;
import com.gymapp.backend.dto.workout.ExerciseSearchResultDTO;
import com.gymapp.backend.dto.workout.WorkoutResponseDTO;
import com.gymapp.backend.entity.Workout;
import com.gymapp.backend.mapper.WorkoutMapper;
import com.gymapp.backend.service.model.WorkoutModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WorkoutMapperImpl implements WorkoutMapper {
    @Override
    public WorkoutModel toModel(Workout entity) {
        return WorkoutModel.builder()
                .id(entity.getId())
                .userId(entity.getUser(). getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .isActive(entity.getIsActive())
                .build();
    }

    @Override
    public Workout toEntity(WorkoutModel model) {
        return Workout.builder()
                .id(model.getId())
                .name(model.getName())
                .description(model.getDescription())
                .isActive(model.getIsActive())
                .build();
    }

    @Override
    public WorkoutModel toModelFromCreateDTO(CreateWorkoutRequestDTO dto) {
        return WorkoutModel.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .isActive(true)
                .build();
    }

    @Override
    public WorkoutResponseDTO toResponseDTO(Workout workout, List<ExerciseSearchResultDTO> exercises) {
        return WorkoutResponseDTO.builder()
                .id(workout.getId())
                .name(workout.getName())
                .description(workout.getDescription())
                .workoutExercises(exercises)
                .build();
    }
}
