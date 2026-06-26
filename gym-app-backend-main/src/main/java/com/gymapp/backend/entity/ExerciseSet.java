package com.gymapp.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exercise_sets", indexes = {
        @Index(name = "idx_set_session_exercise", columnList = "session_id, workout_exercise_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private WorkoutSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_exercise_id", nullable = false)
    private WorkoutExercise workoutExercise;
    private Integer setNumber;
    private Integer reps;
    private Double weight;
}
