package com.gymapp.backend.mapper;

import com.gymapp.backend.entity.WorkoutExercise;
import com.gymapp.backend.service.model.WorkoutExerciseModel;

public interface WorkoutExerciseMapper {
    WorkoutExerciseModel toModel(WorkoutExercise entity);
    WorkoutExercise toEntity(WorkoutExerciseModel model);
}
