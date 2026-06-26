package com.gymapp.backend.repository;

import com.gymapp.backend.entity.Exercise;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByMuscleGroupAndNameContainingIgnoreCase(String muscleGroup, String name, Pageable pageable);
}
