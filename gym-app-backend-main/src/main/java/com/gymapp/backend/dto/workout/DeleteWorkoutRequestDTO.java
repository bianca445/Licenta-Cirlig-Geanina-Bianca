package com.gymapp.backend.dto.workout;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeleteWorkoutRequestDTO {
    private Long workoutId;
}
