package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.workout.ExerciseSearchResultDTO;
import com.gymapp.backend.dto.workout.ExerciseSelectionDTO;
import com.gymapp.backend.entity.Exercise;
import com.gymapp.backend.service.model.ExerciseModel;

public interface ExerciseMapper {
    ExerciseModel toModel(Exercise entity);
    Exercise toEntity(ExerciseModel model);
    ExerciseSearchResultDTO toSearchResultDTO(ExerciseModel model);
    ExerciseModel toModelFromSelection(ExerciseSelectionDTO dto);
}
