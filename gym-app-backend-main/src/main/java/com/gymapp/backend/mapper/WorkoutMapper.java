package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.workout.CreateWorkoutRequestDTO;
import com.gymapp.backend.dto.workout.ExerciseSearchResultDTO;
import com.gymapp.backend.dto.workout.WorkoutResponseDTO;
import com.gymapp.backend.entity.Workout;
import com.gymapp.backend.service.model.WorkoutModel;

import java.util.List;

public interface WorkoutMapper {
    WorkoutModel toModel(Workout entity);
    Workout toEntity(WorkoutModel model);
    WorkoutModel toModelFromCreateDTO(CreateWorkoutRequestDTO dto);
    WorkoutResponseDTO toResponseDTO(Workout workout, List<ExerciseSearchResultDTO> exercises);
}
