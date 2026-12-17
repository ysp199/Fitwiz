package com.fitwiz.activityservice.dto;

import com.fitwiz.activityservice.model.ActivityType;
import com.fitwiz.activityservice.model.ActivityAnalysisStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;


@Data
public class ActivityResponseDto {
    private String id;
    private Long userId;
    private ActivityType type;
    private Integer duration;
    private Integer caloriesBurned;
    private LocalDateTime startTime;
    private ActivityAnalysisStatus analysisStatus;
    private Map<String, Object> additionalMetrics;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
