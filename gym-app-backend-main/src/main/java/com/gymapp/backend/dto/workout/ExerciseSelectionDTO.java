package com.gymapp.backend.dto.workout;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseSelectionDTO {
    private String name;
    private String muscleGroup;
}
