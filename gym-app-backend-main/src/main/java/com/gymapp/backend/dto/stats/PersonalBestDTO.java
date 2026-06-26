package com.gymapp.backend.dto.stats;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalBestDTO {
    private String exerciseName;
    private String muscleGroup;
    private double maxWeight;
    private int reps;
    private LocalDateTime date;
}
