package com.gymapp.backend.controller;

import com.gymapp.backend.dto.MessageResponse;
import com.gymapp.backend.dto.workout.*;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.exception.InvalidCredentialsException;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
public class WorkoutController {
    private final WorkoutService workoutService;
    private final UserRepository userRepository;

    @PostMapping("/create")
    public ResponseEntity<Void> createWorkout(@RequestBody CreateWorkoutRequestDTO dto) {
        workoutService.createWorkout(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/search-exercises")
    public ResponseEntity<List<ExerciseSearchResultDTO>> searchExercises(@RequestBody ExerciseSelectionDTO dto) {
        return ResponseEntity.ok(workoutService.searchExercises(dto));
    }

    @GetMapping("/all")
    public ResponseEntity<List<WorkoutResponseDTO>> getUserWorkouts() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        return ResponseEntity.ok(workoutService.getUserWorkouts(user.getId()));
    }

    @PatchMapping("/edit")
    public ResponseEntity<WorkoutResponseDTO> editWorkoutExercise(@RequestBody EditWorkoutRequestDTO dto) {
        WorkoutResponseDTO updatedWorkout = workoutService.editWorkoutExercise(dto);
        return ResponseEntity.ok(updatedWorkout);
    }

    @PostMapping("/{workoutId}")
    public ResponseEntity<MessageResponse> deleteWorkout(@RequestBody DeleteWorkoutRequestDTO dto) {
        workoutService.deleteWorkout(dto.getWorkoutId());
        return ResponseEntity.ok(new MessageResponse("Workout deleted successfully"));
    }
}
