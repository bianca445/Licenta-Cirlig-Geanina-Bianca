package com.gymapp.backend.repository;

import com.gymapp.backend.entity.ExerciseSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExerciseSetRepository extends JpaRepository<ExerciseSet, Long> {
    List<ExerciseSet> findBySession_Id(Long sessionId);
    long countBySession_IdAndWorkoutExercise_Id(Long sessionId, Long workoutExerciseId);
    boolean existsBySession_Id(Long sessionId);

    @Query("SELECT es FROM ExerciseSet es " +
            "JOIN FETCH es.session ws " +
            "JOIN FETCH es.workoutExercise we " +
            "JOIN FETCH we.exercise e " +
            "WHERE ws.user.id = :userId")
    List<ExerciseSet> findAllSetsForUser(@Param("userId") UUID userId);

    @Query("SELECT e.muscleGroup, COUNT(es.id) " +
            "FROM ExerciseSet es " +
            "JOIN es.workoutExercise we " +
            "JOIN we.exercise e " +
            "JOIN es.session ws " +
            "WHERE ws.user.id = :userId " +
            "AND ws.date BETWEEN :start AND :end " +
            "GROUP BY e.muscleGroup")
    List<Object[]> countSetsByMuscleGroupInPeriod(@Param("userId") UUID userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
