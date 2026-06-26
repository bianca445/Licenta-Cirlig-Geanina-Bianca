package com.gymapp.backend.service.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutSessionModel {
    private Long id;
    private Long workoutId;
    private UUID userId;
    private LocalDateTime date;
    private Integer durationMinutes;
}
