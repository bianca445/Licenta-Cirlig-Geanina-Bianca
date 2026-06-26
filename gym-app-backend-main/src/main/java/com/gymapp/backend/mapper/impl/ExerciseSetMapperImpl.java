package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.dto.workout.AddSetRequestDTO;
import com.gymapp.backend.dto.workout.ExerciseSetResponseDTO;
import com.gymapp.backend.entity.ExerciseSet;
import com.gymapp.backend.mapper.ExerciseSetMapper;
import com.gymapp.backend.service.model.ExerciseSetModel;
import org.springframework.stereotype.Component;

@Component
public class ExerciseSetMapperImpl implements ExerciseSetMapper {
    @Override
    public ExerciseSet toEntity(ExerciseSetModel model) {
        if (model == null) return null;
        return ExerciseSet.builder()
                .id(model.getId())
                .reps(model.getReps())
                .weight(model.getWeight())
                .build();
    }

    @Override
    public ExerciseSetModel toModel(ExerciseSet entity) {
        if (entity == null) return null;
        return ExerciseSetModel.builder()
                .id(entity.getId())
                .sessionId(entity.getSession().getId())
                .workoutExerciseId(entity.getWorkoutExercise().getExercise().getId()).setNumber(entity.getSetNumber())
                .reps(entity.getReps())
                .weight(entity.getWeight())
                .build();
    }

    @Override
    public ExerciseSetModel fromAddRequest(AddSetRequestDTO dto) {
        if (dto == null) return null;
        return ExerciseSetModel.builder()
                .sessionId(dto.getSessionId())
                .workoutExerciseId(dto.getWorkoutExerciseId())
                .setNumber(dto.getSetNumber())
                .reps(dto.getReps())
                .weight(dto.getWeight())
                .build();
    }

    @Override
    public ExerciseSetResponseDTO toResponseDTO(ExerciseSetModel model) {
        if (model == null) return null;
        return ExerciseSetResponseDTO.builder()
                .id(model.getId())
                .sessionId(model.getSessionId())
                .workoutExerciseId(model.getWorkoutExerciseId())
                .setNumber(model.getSetNumber())
                .reps(model.getReps())
                .weight(model.getWeight())
                .build();
    }
}
