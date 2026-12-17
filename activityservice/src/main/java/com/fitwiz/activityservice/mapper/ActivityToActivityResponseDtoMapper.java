package com.fitwiz.activityservice.mapper;

import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.model.Activity;
import org.springframework.stereotype.Component;

@Component
public class ActivityToActivityResponseDtoMapper {

    public ActivityResponseDto toActivityResponseDto(Activity activity) {
        ActivityResponseDto responseDto = new ActivityResponseDto();
        responseDto.setId(activity.getId());
        responseDto.setUserId(activity.getUserId());
        responseDto.setType(activity.getType());
        responseDto.setDuration(activity.getDuration());
        responseDto.setCaloriesBurned(activity.getCaloriesBurned());
        responseDto.setStartTime(activity.getStartTime());
        responseDto.setAnalysisStatus(activity.getAnalysisStatus());
        responseDto.setAdditionalMetrics(activity.getAdditionalMetrics());
        responseDto.setCreatedAt(activity.getCreatedAt());
        responseDto.setUpdatedAt(activity.getUpdatedAt());
        return responseDto;
    }
}
