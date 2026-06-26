package com.gymapp.backend.dto.workout;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StartSessionRequestDTO {
    private Long workoutId;
}
