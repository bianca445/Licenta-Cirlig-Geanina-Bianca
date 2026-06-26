package com.gymapp.backend.dto.workout;

import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutResponseDTO {
    private Long id;
    private String name;
    private String description;
    private List<ExerciseSearchResultDTO> workoutExercises;
}
