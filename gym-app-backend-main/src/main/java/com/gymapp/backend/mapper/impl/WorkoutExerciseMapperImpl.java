package com.gymapp.backend.mapper.impl;

import com.gymapp.backend.entity.WorkoutExercise;
import com.gymapp.backend.mapper.ExerciseMapper;
import com.gymapp.backend.mapper.WorkoutExerciseMapper;
import com.gymapp.backend.mapper.WorkoutMapper;
import com.gymapp.backend.service.model.WorkoutExerciseModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkoutExerciseMapperImpl implements WorkoutExerciseMapper {

    @Override
    public WorkoutExerciseModel toModel(WorkoutExercise entity) {
        return WorkoutExerciseModel.builder()
                .id(entity.getId())
                .workoutId(entity.getWorkout().getId())
                .exerciseId(entity.getExercise().getId())
                .isActive(entity.getIsActive())
                .build();
    }

    @Override
    public WorkoutExercise toEntity(WorkoutExerciseModel model) {
        return WorkoutExercise.builder()
                .id(model.getId())
                .isActive(model.getIsActive())
                .build();
    }
}
