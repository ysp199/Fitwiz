package com.fitwiz.activityservice.dto;

import com.fitwiz.activityservice.model.ActivityType;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ActivityRequestDto {
    @NotNull
    private ActivityType type;
    @NotNull @Positive
    private Integer duration;
    @NotNull @Positive
    private Integer caloriesBurned;
    private LocalDateTime startTime;
    @Size(max = 20)
    private Map<String, Object> additionalMetrics;
}
