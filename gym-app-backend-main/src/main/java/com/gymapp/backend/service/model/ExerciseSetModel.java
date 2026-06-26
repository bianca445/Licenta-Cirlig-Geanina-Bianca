package com.gymapp.backend.service.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseSetModel {
    private Long id;
    private Long sessionId;
    private Long workoutExerciseId;
    private Integer setNumber;
    private Integer reps;
    private Double weight;
}
