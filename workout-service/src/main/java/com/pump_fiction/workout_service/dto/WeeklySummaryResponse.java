package com.pump_fiction.workout_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklySummaryResponse {
    private UUID userId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private List<WeekData> weeks;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeekData {
        private LocalDate weekStart;
        private Long workoutCount;
        private Double totalVolume;
    }
}
