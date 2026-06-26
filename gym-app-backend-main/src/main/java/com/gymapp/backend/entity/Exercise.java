package com.gymapp.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exercises", indexes = {
        @Index(name = "idx_exercises_muscle_group", columnList = "muscle_group")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "muscle_group", nullable = false)
    private String muscleGroup;
}
