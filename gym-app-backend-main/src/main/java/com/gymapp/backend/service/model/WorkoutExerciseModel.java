package com.gymapp.backend.service.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutExerciseModel {
    private Long id;
    private Long workoutId;
    private Long exerciseId;
    private Boolean isActive;
}
