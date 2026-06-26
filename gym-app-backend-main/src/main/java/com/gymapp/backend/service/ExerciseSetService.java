package com.gymapp.backend.service;

import com.gymapp.backend.dto.MessageResponse;
import com.gymapp.backend.dto.workout.AddSetRequestDTO;

public interface ExerciseSetService {
    MessageResponse addSet(AddSetRequestDTO dto);
}
