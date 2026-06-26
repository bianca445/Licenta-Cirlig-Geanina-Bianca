package com.gymapp.backend.dto.workout;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateWorkoutRequestDTO {
    private String name;
    private String description;
    private List<Long> workoutExerciseIds;
}
