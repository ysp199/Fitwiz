package com.fitwiz.activityservice.service;

import com.fitwiz.activityservice.dto.ActivityRequestDto;
import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.exception.ActivityNotFoundException;
import com.fitwiz.activityservice.mapper.ActivityToActivityResponseDtoMapper;
import com.fitwiz.activityservice.model.Activity;
import com.fitwiz.activityservice.model.ActivityAnalysisStatus;
import com.fitwiz.activityservice.repository.ActivityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class ActivityService {
    private static final Set<String> ALLOWED_METRIC_KEYS = Set.of(
            "distance", "averageSpeed", "maxHeartRate", "averageHeartRate", "steps",
            "incline", "elevationGain", "sets", "reps", "weight", "pace", "cadence",
            "laps", "strokeCount", "restSeconds"
    );

    private final ActivityRepository activityRepository;
    private final ActivityToActivityResponseDtoMapper activityMapper;
    private final UserValidationService userValidationService;
    private final RabbitTemplate rabbitTemplate;

    @Value("${activity.rabbitmq.exchange}")
    private String exchange;

    @Value("${activity.rabbitmq.routing-key}")
    private String routingKey;

    public ActivityService(ActivityRepository activityRepository,
                           ActivityToActivityResponseDtoMapper activityMapper,
                           UserValidationService userValidationService,
                           RabbitTemplate rabbitTemplate) {
        this.activityRepository = activityRepository;
        this.activityMapper = activityMapper;
        this.userValidationService = userValidationService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public ActivityResponseDto trackActivity(ActivityRequestDto request, String accessToken) {
        Long userId = userValidationService.getAuthenticatedUserId(accessToken);
        validateMetrics(request.getAdditionalMetrics());

        Activity activity = Activity.builder()
                .userId(userId)
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurned(request.getCaloriesBurned())
                .startTime(request.getStartTime())
                .additionalMetrics(request.getAdditionalMetrics())
                .analysisStatus(ActivityAnalysisStatus.PENDING)
                .build();

        Activity savedActivity = activityRepository.save(activity);
        publishIfPending(savedActivity);
        return activityMapper.toActivityResponseDto(savedActivity);
    }

    public List<ActivityResponseDto> getUserActivities(String accessToken) {
        Long userId = userValidationService.getAuthenticatedUserId(accessToken);
        return activityRepository.findByUserId(userId).stream()
                .map(activityMapper::toActivityResponseDto)
                .toList();
    }

    public ActivityResponseDto getActivityById(String activityId, String accessToken) {
        Long userId = userValidationService.getAuthenticatedUserId(accessToken);
        return activityRepository.findByIdAndUserId(activityId, userId)
                .map(activityMapper::toActivityResponseDto)
                .orElseThrow(() -> new ActivityNotFoundException(activityId));
    }

    public void publishIfPending(Activity activity) {
        if (activity.getAnalysisStatus() != ActivityAnalysisStatus.PENDING) return;
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, activity);
            activity.setAnalysisStatus(ActivityAnalysisStatus.QUEUED);
            activityRepository.save(activity);
        } catch (Exception e) {
            log.error("Failed to enqueue analysis for activity {}. It remains pending for retry.", activity.getId(), e);
        }
    }

    private void validateMetrics(Map<String, Object> metrics) {
        if (metrics == null) return;
        for (var entry : metrics.entrySet()) {
            if (!ALLOWED_METRIC_KEYS.contains(entry.getKey())) {
                throw new IllegalArgumentException("Unsupported activity metric: " + entry.getKey());
            }
            if (!(entry.getValue() instanceof Number number) || !Double.isFinite(number.doubleValue())) {
                throw new IllegalArgumentException("Activity metrics must contain finite numeric values");
            }
        }
    }
}
