package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.workout.*;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.Workout;
import com.gymapp.backend.entity.WorkoutSession;
import com.gymapp.backend.exception.AccessDeniedException;
import com.gymapp.backend.exception.InvalidInputException;
import com.gymapp.backend.mapper.ExerciseSetMapper;
import com.gymapp.backend.mapper.WorkoutSessionMapper;
import com.gymapp.backend.repository.ExerciseSetRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.repository.WorkoutRepository;
import com.gymapp.backend.repository.WorkoutSessionRepository;
import com.gymapp.backend.service.WorkoutSessionService;
import com.gymapp.backend.service.model.WorkoutSessionModel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutSessionServiceImpl implements WorkoutSessionService {
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutSessionMapper sessionMapper;
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final ExerciseSetMapper exerciseSetMapper;

    @Override
    @Transactional
    public StartWorkoutSessionResponseDTO startSession(StartSessionRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Optional<WorkoutSession> activeSession = sessionRepository.findByUser_IdAndDurationMinutes(user.getId(), 0);
        if (activeSession.isPresent()){
            WorkoutSession session = activeSession.get();
            if (session.getDate().isBefore(LocalDateTime.now().minusHours(3))) {
                session.setDurationMinutes(1);
                sessionRepository.save(session);
            }else{
                throw new InvalidInputException("You already have an active workout session.");
            }
        }

        Workout workout = workoutRepository.findById(dto.getWorkoutId())
                .orElseThrow(() -> new InvalidInputException("Workout not found"));

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Unauthorized: This workout does not belong to you");
        }

        if (!workout.getIsActive()) {
            throw new InvalidInputException("Cannot start a session for an inactive workout");
        }

        WorkoutSessionModel model = sessionMapper.fromStartRequest(dto, user.getId());
        model.setDate(LocalDateTime.now());
        WorkoutSession sessionEntity = sessionMapper.toEntity(model);
        sessionEntity.setWorkout(workout);
        sessionEntity.setUser(user);

        WorkoutSession savedEntity = sessionRepository.save(sessionEntity);

        Optional<WorkoutSession> lastSession = sessionRepository.findTopByWorkout_IdAndUser_IdAndIdNotOrderByDateDesc(
                dto.getWorkoutId(),
                user.getId(),
                savedEntity.getId()
        );
        List<ExerciseSetResponseDTO> lastSets = new ArrayList<>();
        if (lastSession.isPresent()) {
            lastSets = exerciseSetRepository.findBySession_Id(lastSession.get().getId())
                    .stream()
                    .map(exerciseSetMapper::toModel)
                    .map(exerciseSetMapper::toResponseDTO)
                    .collect(Collectors.toList());
        }

        return StartWorkoutSessionResponseDTO.builder()
                .sessionId(savedEntity.getId())
                .lastSessionSets(lastSets)
                .build();
    }

    @Override
    @Transactional
    public WorkoutSessionResponseDTO finishSession(FinishSessionRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        WorkoutSession session = sessionRepository.findById(dto.getSessionId())
                .orElseThrow(() -> new InvalidInputException("Session not found"));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Unauthorized: This session does not belong to you");
        }

        boolean hasSets = exerciseSetRepository.existsBySession_Id(session.getId());
        if (!hasSets) {
            sessionRepository.delete(session);
            throw new InvalidInputException("Session discarded: No exercises recorded.");
        }

        if (session.getDurationMinutes() != null && session.getDurationMinutes() > 0) {
            throw new InvalidInputException("Session is already finished");
        }

        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(session.getDate(), LocalDateTime.now());

        session.setDurationMinutes((int) Math.max(1, minutes));

        WorkoutSession updatedSession = sessionRepository.save(session);

        return sessionMapper.toResponseDTO(sessionMapper.toModel(updatedSession));
    }
}
