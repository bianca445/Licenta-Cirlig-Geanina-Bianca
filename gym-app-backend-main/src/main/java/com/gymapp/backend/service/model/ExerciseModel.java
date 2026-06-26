package com.gymapp.backend.service.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseModel {
    private Long id;
    private String name;
    private String muscleGroup;
}
