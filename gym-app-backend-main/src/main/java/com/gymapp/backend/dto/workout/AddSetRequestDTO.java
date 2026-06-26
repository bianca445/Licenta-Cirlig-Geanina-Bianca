package com.gymapp.backend.dto.workout;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddSetRequestDTO {
    private Long sessionId;
    private Long workoutExerciseId;
    private Integer setNumber;
    private Integer reps;
    private Double weight;
}
