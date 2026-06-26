package com.gymapp.backend.dto.workout;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EditWorkoutRequestDTO {
    private Long workoutId;
    private Long exerciseId;
    @JsonProperty("adding")
    private boolean isAdding;
}
