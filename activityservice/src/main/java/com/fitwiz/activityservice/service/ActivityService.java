package com.fitwiz.activityservice.service;

import com.fitwiz.activityservice.dto.ActivityRequestDto;
import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.exception.ActivityNotFoundException;
import com.fitwiz.activityservice.exception.UserNotFoundException;
import com.fitwiz.activityservice.mapper.ActivityToActivityResponseDtoMapper;
import com.fitwiz.activityservice.model.Activity;
import com.fitwiz.activityservice.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityToActivityResponseDtoMapper activityMapper;
    private final UserValidationService userValidationService;

    public ActivityService(ActivityRepository activityRepository,
                           ActivityToActivityResponseDtoMapper activityMapper,
                           UserValidationService userValidationService) {
        this.activityRepository = activityRepository;
        this.activityMapper = activityMapper;
        this.userValidationService = userValidationService;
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
