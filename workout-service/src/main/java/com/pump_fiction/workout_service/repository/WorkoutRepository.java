package com.pump_fiction.workout_service.repository;

import com.pump_fiction.workout_service.entity.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, UUID> {
    
    Optional<Workout> findByIdAndUserId(UUID id, UUID userId);
    
    Page<Workout> findByUserIdAndDateBetween(
        UUID userId, 
        LocalDate startDate, 
        LocalDate endDate, 
        Pageable pageable
    );
    
    Page<Workout> findByUserIdAndDateBetweenAndExerciseContainingIgnoreCase(
        UUID userId, 
        LocalDate startDate, 
        LocalDate endDate, 
        String exercise, 
        Pageable pageable
    );
    
    @Query("SELECT w FROM Workout w WHERE w.userId = :userId " +
           "AND w.date BETWEEN :startDate AND :endDate " +
           "ORDER BY w.date DESC, w.createdAt DESC")
    List<Workout> findByUserIdAndDateRange(
        @Param("userId") UUID userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
