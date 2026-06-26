package com.gymapp.backend.mapper;

import com.gymapp.backend.dto.workout.AddSetRequestDTO;
import com.gymapp.backend.dto.workout.ExerciseSetResponseDTO;
import com.gymapp.backend.entity.ExerciseSet;
import com.gymapp.backend.service.model.ExerciseSetModel;

public interface ExerciseSetMapper {
    ExerciseSet toEntity(ExerciseSetModel model);
    ExerciseSetModel toModel(ExerciseSet entity);
    ExerciseSetModel fromAddRequest(AddSetRequestDTO dto);
    ExerciseSetResponseDTO toResponseDTO(ExerciseSetModel model);

}
