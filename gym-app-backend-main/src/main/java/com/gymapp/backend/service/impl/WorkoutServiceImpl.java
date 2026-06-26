package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.workout.*;
import com.gymapp.backend.entity.Exercise;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.Workout;
import com.gymapp.backend.entity.WorkoutExercise;
import com.gymapp.backend.exception.InvalidInputException;
import com.gymapp.backend.mapper.ExerciseMapper;
import com.gymapp.backend.mapper.WorkoutMapper;
import com.gymapp.backend.repository.ExerciseRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.repository.WorkoutExerciseRepository;
import com.gymapp.backend.repository.WorkoutRepository;
import com.gymapp.backend.service.WorkoutService;
import com.gymapp.backend.service.model.WorkoutModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutServiceImpl implements WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutMapper workoutMapper;
    private final UserRepository userRepository;
    private final ExerciseMapper exerciseMapper;

    @Override
    @Transactional
    public void createWorkout(CreateWorkoutRequestDTO dto) {

        if (dto.getWorkoutExerciseIds() != null && dto.getWorkoutExerciseIds().size() > 20) {
            throw new InvalidInputException("A workout cannot have more than 20 exercises.");
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        WorkoutModel model = workoutMapper.toModelFromCreateDTO(dto);
        Workout workoutEntity = workoutMapper.toEntity(model);
        workoutEntity.setUser(user);

        workoutRepository.save(workoutEntity);

        for(Long exerciseId : dto.getWorkoutExerciseIds()){
            Exercise exercise = exerciseRepository.findById(exerciseId)
                    .orElseThrow(() -> new InvalidInputException("Exercise not found"));

            WorkoutExercise workoutExercise = WorkoutExercise.builder()
                    .workout(workoutEntity)
                    .exercise(exercise)
                    .isActive(true)
                    .build();

            workoutExerciseRepository.save(workoutExercise);
        }
    }

    @Override
    public List<ExerciseSearchResultDTO> searchExercises(ExerciseSelectionDTO dto){
        Pageable topTen = PageRequest.of(0, 10);

        List<Exercise> exercises = exerciseRepository.findByMuscleGroupAndNameContainingIgnoreCase(
                dto.getMuscleGroup(),
                dto.getName(),
                topTen
        );

        return exercises.stream()
                .map(exerciseMapper::toModel)
                .map(exerciseMapper::toSearchResultDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkoutResponseDTO> getUserWorkouts(UUID userId) {
        List<Workout> workouts = workoutRepository.findByUser_IdAndIsActiveTrue(userId);

        List<WorkoutResponseDTO> response = new ArrayList<>();

        for (Workout workout : workouts){
            List<WorkoutExercise> weList = workoutExerciseRepository.findByWorkout_IdAndIsActiveTrue(workout.getId());

            response.add(workoutMapper.toResponseDTO(workout, mapToExerciseDTOs(weList)));
        }
        return response;
    }

    @Override
    public WorkoutResponseDTO editWorkoutExercise(EditWorkoutRequestDTO dto) {
        if(dto.isAdding()){
            WorkoutExercise existing = workoutExerciseRepository.findByWorkout_IdAndExercise_Id(dto.getWorkoutId(), dto.getExerciseId())
                    .orElse(null);

            if (existing != null) {
                existing.setIsActive(true);
                workoutExerciseRepository.save(existing);
            } else{
                Exercise exercise = exerciseRepository.findById(dto.getExerciseId())
                        .orElseThrow(() -> new InvalidInputException("Exercise not found"));
                Workout workout = workoutRepository.findById(dto.getWorkoutId())
                        .orElseThrow(() -> new InvalidInputException("Workout not found"));

                workoutExerciseRepository.save(WorkoutExercise.builder()
                        .workout(workout).exercise(exercise).isActive(true).build());
            }

            long activeCount = workoutExerciseRepository.countByWorkout_IdAndIsActiveTrue(dto.getWorkoutId());
            if (activeCount > 20){
                throw new InvalidInputException("Maximum 20 exercises allowed.");
            }

        } else{
            WorkoutExercise we = workoutExerciseRepository.findByWorkout_IdAndExercise_Id(dto.getWorkoutId(), dto.getExerciseId())
                    .orElseThrow(() -> new InvalidInputException("Exercise not found in this workout"));

            we.setIsActive(false);
            workoutExerciseRepository.save(we);
        }

        Workout workout = workoutRepository.findById(dto.getWorkoutId())
                .orElseThrow(() -> new InvalidInputException("Workout not found"));

        List<WorkoutExercise> weList = workoutExerciseRepository.findByWorkout_IdAndIsActiveTrue(workout.getId());

        return workoutMapper.toResponseDTO(workout, mapToExerciseDTOs(weList));
    }

    @Override
    @Transactional
    public void deleteWorkout(Long workoutId) {
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new InvalidInputException("Workout not found"));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new InvalidInputException("Unauthorized to delete this workout");
        }

        workout.setIsActive(false);
        workoutRepository.save(workout);

        List<WorkoutExercise> exercises = workoutExerciseRepository.findByWorkout_IdAndIsActiveTrue(workoutId);
        for (WorkoutExercise we : exercises) {
            we.setIsActive(false);
        }
        workoutExerciseRepository.saveAll(exercises);
    }

    private List<ExerciseSearchResultDTO> mapToExerciseDTOs(List<WorkoutExercise> weList) {
        return weList.stream()
                .map(we -> ExerciseSearchResultDTO.builder()
                        .id(we.getExercise().getId())
                        .name(we.getExercise().getName())
                        .muscleGroup(we.getExercise().getMuscleGroup())
                        .build())
                .collect(Collectors.toList());
    }
}
