package com.gymapp.backend.dto.clientTrainer;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientLastSessionSummaryDTO {
    private LocalDateTime sessionDate;
    private Integer durationMinutes;
    private String workoutName;
    private List<SimpleExerciseDTO> exercises;
}
