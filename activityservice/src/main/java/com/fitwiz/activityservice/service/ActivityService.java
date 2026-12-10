package com.fitwiz.activityservice.service;

import com.fitwiz.activityservice.dto.ActivityRequestDto;
import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.exception.ActivityNotFoundException;
import com.fitwiz.activityservice.exception.UserNotFoundException;
import com.fitwiz.activityservice.mapper.ActivityToActivityResponseDtoMapper;
import com.fitwiz.activityservice.model.Activity;
import com.fitwiz.activityservice.repository.ActivityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ActivityService {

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
                           UserValidationService userValidationService, RabbitTemplate rabbitTemplate) {
        this.activityRepository = activityRepository;
        this.activityMapper = activityMapper;
        this.userValidationService = userValidationService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public ActivityResponseDto trackActivity(ActivityRequestDto activityRequestDto){
        Long userId = activityRequestDto.getUserId();
        if (!userValidationService.validateUser(userId)) {
            throw new UserNotFoundException(userId);
        }

        Activity activity = Activity.builder()
                .userId(userId)
                .type(activityRequestDto.getType())
                .duration(activityRequestDto.getDuration())
                .caloriesBurned(activityRequestDto.getCaloriesBurned())
                .startTime(activityRequestDto.getStartTime())
                .additionalMetrics(activityRequestDto.getAdditionalMetrics())
                .build();

        Activity savedActivity = activityRepository.save(activity);
        //Publish to RabbitMQ for AI Processing
        try{
            rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
        } catch (Exception e) {
            log.error("Failed to publish activity to rabbitMQ : ", e);
        }

        return activityMapper.toActivityResponseDto(savedActivity);
    }

    public List<ActivityResponseDto> getUserActivities(Long userId) {
        List<Activity> userActivities = activityRepository.findByUserId(userId);
        return userActivities.stream().map(activityMapper::toActivityResponseDto).toList();
    }

    public ActivityResponseDto getActivityById(String activityId) {
        return activityRepository.findById(activityId).map(activityMapper::toActivityResponseDto).orElseThrow(() -> new ActivityNotFoundException(activityId));
    }
}
