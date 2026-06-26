package com.gymapp.backend.controller;

import com.gymapp.backend.dto.MessageResponse;
import com.gymapp.backend.dto.workout.AddSetRequestDTO;
import com.gymapp.backend.service.ExerciseSetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sets")
@RequiredArgsConstructor
public class ExerciseSetController {
    private final ExerciseSetService exerciseSetService;

    @PostMapping("/add")
    public ResponseEntity<MessageResponse> addSet(@RequestBody AddSetRequestDTO dto) {
        MessageResponse response = exerciseSetService.addSet(dto);
        return ResponseEntity.ok(response);
    }
}