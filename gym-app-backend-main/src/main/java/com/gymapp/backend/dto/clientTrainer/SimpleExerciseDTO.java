package com.gymapp.backend.dto.clientTrainer;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimpleExerciseDTO {
    private String name;
    private String muscleGroup;
}
