package com.gymapp.backend.controller;

import com.gymapp.backend.dto.workout.FinishSessionRequestDTO;
import com.gymapp.backend.dto.workout.StartSessionRequestDTO;
import com.gymapp.backend.dto.workout.StartWorkoutSessionResponseDTO;
import com.gymapp.backend.dto.workout.WorkoutSessionResponseDTO;
import com.gymapp.backend.service.WorkoutSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class WorkoutSessionController {
    private final WorkoutSessionService workoutSessionService;

    @PostMapping("/start")
    public ResponseEntity<StartWorkoutSessionResponseDTO> startSession(@RequestBody StartSessionRequestDTO dto) {
        StartWorkoutSessionResponseDTO response = workoutSessionService.startSession(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/finish")
    public ResponseEntity<WorkoutSessionResponseDTO> finishSession(@RequestBody FinishSessionRequestDTO dto) {
        WorkoutSessionResponseDTO response = workoutSessionService.finishSession(dto);
        return ResponseEntity.ok(response);
    }
}
