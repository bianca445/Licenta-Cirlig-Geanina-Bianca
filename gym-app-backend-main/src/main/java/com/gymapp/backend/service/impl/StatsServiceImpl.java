package com.gymapp.backend.service.impl;

import com.gymapp.backend.dto.stats.PersonalBestDTO;
import com.gymapp.backend.dto.stats.WeeklyActivityDTO;
import com.gymapp.backend.entity.ExerciseSet;
import com.gymapp.backend.entity.User;
import com.gymapp.backend.entity.enums.UserRole;
import com.gymapp.backend.exception.AccessDeniedException;
import com.gymapp.backend.repository.ExerciseSetRepository;
import com.gymapp.backend.repository.UserRepository;
import com.gymapp.backend.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonalBestDTO> getPersonalBests() {
        User user = getCurrentUser();
        if (user.getRole() == UserRole.TRAINER) {
            throw new AccessDeniedException("Trainers cannot access personal stats");
        }

        UUID userId = getCurrentUser().getId();

        List<ExerciseSet> allSets = exerciseSetRepository.findAllSetsForUser(userId);

        Map<String, List<ExerciseSet>> groupedByExercise = allSets.stream()
                .filter(set -> set.getWorkoutExercise() != null &&
                        set.getWorkoutExercise().getExercise() != null &&
                        set.getWorkoutExercise().getExercise().getName() != null)
                .collect(Collectors.groupingBy(set -> set.getWorkoutExercise().getExercise().getName()));

        List<PersonalBestDTO> results = groupedByExercise.entrySet().stream()
                .map(entry -> {
                    ExerciseSet bestSet = entry.getValue().stream()
                            .max(Comparator.comparingDouble(s -> s.getWeight() != null ? s.getWeight() : 0.0))
                            .orElse(null);

                    if (bestSet == null) return null;

                    return PersonalBestDTO.builder()
                            .exerciseName(entry.getKey())
                            .muscleGroup(bestSet.getWorkoutExercise().getExercise().getMuscleGroup())
                            .maxWeight(bestSet.getWeight())
                            .reps(bestSet.getReps())
                            .date(bestSet.getSession().getDate())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return results;
    }

    @Override
    public WeeklyActivityDTO getWeeklyActivity() {
        UUID userId = getCurrentUser().getId();

        LocalDateTime now =  LocalDateTime.now();
        LocalDateTime currentWeekStart = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .with(LocalTime.MIN);

        LocalDateTime prevWeekStart = currentWeekStart.minusWeeks(1);
        LocalDateTime prevWeekEnd = currentWeekStart.minusSeconds(1);

        Map<String, Long> currentStats = getSetsByMuscleGroupForPeriod(userId, currentWeekStart, now);
        Map<String, Long> prevStats = getSetsByMuscleGroupForPeriod(userId, prevWeekStart, prevWeekEnd);

        return new WeeklyActivityDTO(currentStats, prevStats);
    }

    private Map<String, Long> getSetsByMuscleGroupForPeriod(UUID userId, LocalDateTime start, LocalDateTime end) {
        List<Object[]> results = exerciseSetRepository.countSetsByMuscleGroupInPeriod(userId, start, end);

        return results.stream().collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
        ));
    }
}
