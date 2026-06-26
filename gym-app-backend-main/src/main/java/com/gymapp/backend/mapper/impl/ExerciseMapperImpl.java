package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.workout.ExerciseSearchResultDTO;
import com.gymapp.backend.dto.workout.ExerciseSelectionDTO;
import com.gymapp.backend.entity.Exercise;
import com.gymapp.backend.mapper.ExerciseMapper;
import com.gymapp.backend.service.model.ExerciseModel;
import org.springframework.stereotype.Component;

@Component
public class ExerciseMapperImpl implements ExerciseMapper {
    @Override
    public ExerciseModel toModel(Exercise entity) {
        return ExerciseModel.builder()
                .id(entity.getId())
                .name(entity.getName())
                .muscleGroup(entity.getMuscleGroup())
                .build();
    }

    @Override
    public Exercise toEntity(ExerciseModel model) {
        return Exercise.builder()
                .id(model.getId())
                .name(model.getName())
                .muscleGroup(model.getMuscleGroup())
                .build();
    }

    @Override
    public ExerciseSearchResultDTO toSearchResultDTO(ExerciseModel model) {
        return ExerciseSearchResultDTO.builder()
                .id(model.getId())
                .name(model.getName())
                .muscleGroup(model.getMuscleGroup())
                .build();
    }

    @Override
    public ExerciseModel toModelFromSelection(ExerciseSelectionDTO dto) {
        return ExerciseModel.builder()
                .name(dto.getName())
                .muscleGroup(dto.getMuscleGroup())
                .build();
    }
}
