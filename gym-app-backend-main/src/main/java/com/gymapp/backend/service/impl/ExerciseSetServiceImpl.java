package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.MessageResponse;
import com.gymapp.backend.dto.workout.AddSetRequestDTO;
import com.gymapp.backend.entity.*;
import com.gymapp.backend.exception.AccessDeniedException;
import com.gymapp.backend.exception.InvalidInputException;
import com.gymapp.backend.mapper.ExerciseSetMapper;
import com.gymapp.backend.repository.*;
import com.gymapp.backend.service.ExerciseSetService;
import com.gymapp.backend.service.model.ExerciseSetModel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExerciseSetServiceImpl implements ExerciseSetService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final ExerciseSetMapper exerciseSetMapper;
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutRepository workoutRepository;
    private final UserRepository userRepository;
    private final WorkoutExerciseRepository  workoutExerciseRepository;

    @Override
    @Transactional
    public MessageResponse addSet(AddSetRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));


        if (dto.getSessionId() == null || dto.getWorkoutExerciseId() == null) {
            throw new InvalidInputException("Session ID and WorkoutExercise ID are required.");
        }

        WorkoutSession session = sessionRepository.findById(dto.getSessionId())
                .orElseThrow(() -> new InvalidInputException("Session not found"));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Unauthorized: This session does not belong to you");
        }

        if (session.getDurationMinutes() != 0) {
            throw new InvalidInputException("Cannot add sets to a finished session");
        }

        Workout workout = workoutRepository.findById(session.getWorkout().getId())
                .orElseThrow(() -> new InvalidInputException("Workout not found"));

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Unauthorized: This workout does not belong to you");
        }

        WorkoutExercise workoutExercise = workoutExerciseRepository.findByWorkout_IdAndExercise_Id(session.getWorkout().getId(), dto.getWorkoutExerciseId())
                .orElseThrow(() -> new InvalidInputException("Workout exercise not found"));

        long currentSetCount = exerciseSetRepository.countBySession_IdAndWorkoutExercise_Id(
                dto.getSessionId(),
                dto.getWorkoutExerciseId()
        );
        if (currentSetCount >= 6) {
            throw new InvalidInputException("Maximum of 5 sets reached for this exercise in this session.");
        }

        if (dto.getSetNumber() == null || dto.getSetNumber() < 1 || dto.getSetNumber() > 5) {
            throw new InvalidInputException("Set number must be between 1 and 5.");
        }
        if (dto.getReps() == null || dto.getReps() < 0 || dto.getReps() > 100) {
            throw new InvalidInputException("Reps must be between 0 and 100.");
        }
        if (dto.getWeight() == null || dto.getWeight() < 0 || dto.getWeight() > 1000) {
            throw new InvalidInputException("Weight must be between 0 and 1000.");
        }

        ExerciseSetModel model = exerciseSetMapper.fromAddRequest(dto);
        ExerciseSet entity = exerciseSetMapper.toEntity(model);
        entity.setSession(session);
        entity.setWorkoutExercise(workoutExercise);
        entity.setSetNumber(dto.getSetNumber());
        exerciseSetRepository.save(entity);
        return new MessageResponse("Set added successfully");
    }
}
