package com.gymapp.backend.dto.workout;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseSearchResultDTO {
    private Long id;
    private String name;
    private String muscleGroup;
}
