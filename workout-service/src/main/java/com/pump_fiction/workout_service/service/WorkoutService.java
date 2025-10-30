package com.pump_fiction.workout_service.service;

import com.pump_fiction.workout_service.dto.*;
import com.pump_fiction.workout_service.entity.Workout;
import com.pump_fiction.workout_service.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutService {
    
    private final WorkoutRepository workoutRepository;
    
    @Transactional
    public WorkoutResponse createWorkout(UUID userId, WorkoutRequest request) {
        Workout workout = new Workout();
        workout.setUserId(userId);
        workout.setDate(request.getDate());
        workout.setExercise(request.getExercise());
        workout.setSets(request.getSets());
        workout.setReps(request.getReps());
        workout.setWeight(request.getWeight());
        workout.setNotes(request.getNotes());
        
        Workout saved = workoutRepository.save(workout);
        return toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public PagedResponse<WorkoutResponse> getWorkouts(
            UUID userId,
            LocalDate from,
            LocalDate to,
            String exercise,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending().and(Sort.by("createdAt").descending()));
        
        Page<Workout> workoutPage;
        if (exercise != null && !exercise.isEmpty()) {
            workoutPage = workoutRepository.findByUserIdAndDateBetweenAndExerciseContainingIgnoreCase(
                userId, from, to, exercise, pageable
            );
        } else {
            workoutPage = workoutRepository.findByUserIdAndDateBetween(
                userId, from, to, pageable
            );
        }
        
        List<WorkoutResponse> content = workoutPage.getContent().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        return new PagedResponse<>(
            content,
            workoutPage.getTotalElements(),
            workoutPage.getTotalPages(),
            workoutPage.getNumber(),
            workoutPage.getSize()
        );
    }
    
    @Transactional(readOnly = true)
    public WorkoutResponse getWorkout(UUID userId, UUID workoutId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
            .orElseThrow(() -> new RuntimeException("Workout not found"));
        return toResponse(workout);
    }
    
    @Transactional
    public WorkoutResponse updateWorkout(UUID userId, UUID workoutId, WorkoutUpdateRequest request) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
            .orElseThrow(() -> new RuntimeException("Workout not found"));
        
        if (request.getExercise() != null) {
            workout.setExercise(request.getExercise());
        }
        if (request.getSets() != null) {
            workout.setSets(request.getSets());
        }
        if (request.getReps() != null) {
            workout.setReps(request.getReps());
        }
        if (request.getWeight() != null) {
            workout.setWeight(request.getWeight());
        }
        if (request.getNotes() != null) {
            workout.setNotes(request.getNotes());
        }
        
        Workout updated = workoutRepository.save(workout);
        return toResponse(updated);
    }
    
    @Transactional
    public void deleteWorkout(UUID userId, UUID workoutId) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, userId)
            .orElseThrow(() -> new RuntimeException("Workout not found"));
        workoutRepository.delete(workout);
    }
    
    @Transactional(readOnly = true)
    public WeeklySummaryResponse getWeeklySummary(UUID userId, Integer weeks, LocalDate from, LocalDate to) {
        // Calculate date range
        LocalDate endDate = to != null ? to : LocalDate.now();
        LocalDate startDate = from != null ? from : endDate.minusWeeks(weeks != null ? weeks : 12);
        
        // Get all workouts in range
        List<Workout> workouts = workoutRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        
        // Group by week
        Map<LocalDate, List<Workout>> weeklyGroups = workouts.stream()
            .collect(Collectors.groupingBy(w -> w.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))));
        
        // Calculate weekly summaries
        List<WeeklySummaryResponse.WeekData> weekDataList = weeklyGroups.entrySet().stream()
            .map(entry -> {
                LocalDate weekStart = entry.getKey();
                List<Workout> weekWorkouts = entry.getValue();
                
                long count = weekWorkouts.size();
                double totalVolume = weekWorkouts.stream()
                    .mapToDouble(w -> w.getSets() * w.getReps() * w.getWeight())
                    .sum();
                
                return new WeeklySummaryResponse.WeekData(weekStart, count, totalVolume);
            })
            .sorted(Comparator.comparing(WeeklySummaryResponse.WeekData::getWeekStart).reversed())
            .collect(Collectors.toList());
        
        return new WeeklySummaryResponse(userId, startDate, endDate, weekDataList);
    }
    
    private WorkoutResponse toResponse(Workout workout) {
        return new WorkoutResponse(
            workout.getId(),
            workout.getDate(),
            workout.getExercise(),
            workout.getSets(),
            workout.getReps(),
            workout.getWeight(),
            workout.getNotes(),
            workout.getCreatedAt(),
            workout.getUpdatedAt()
        );
    }
}
