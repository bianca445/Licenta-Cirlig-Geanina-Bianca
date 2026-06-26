package com.gymapp.backend.dto.workout;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutSessionResponseDTO {
    private Long id;
    private Long workoutId;
    private LocalDateTime date;
    private Integer durationMinutes;
}
