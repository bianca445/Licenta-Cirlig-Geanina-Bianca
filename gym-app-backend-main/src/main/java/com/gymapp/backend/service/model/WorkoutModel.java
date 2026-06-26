package com.gymapp.backend.service.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutModel {
    private Long id;
    private UUID userId;
    private String name;
    private String description;
    private Boolean isActive;
}
