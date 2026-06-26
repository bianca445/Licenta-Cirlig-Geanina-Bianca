package com.gymapp.backend.dto.workout;

import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StartWorkoutSessionResponseDTO {
    private Long sessionId;
    private List<ExerciseSetResponseDTO> lastSessionSets;
}
