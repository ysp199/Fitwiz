package com.fitwiz.activityservice.controller;

import com.fitwiz.activityservice.dto.ActivityRequestDto;
import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.module.ResolutionException;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<ActivityResponseDto> trackActivity(
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody ActivityRequestDto activityRequestDto){
        // The Gateway supplies this from the authenticated user's local profile.
        activityRequestDto.setUserId(userId);
        return ResponseEntity.ok(activityService.trackActivity(activityRequestDto));
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponseDto>> getUserActivities(@RequestHeader("X-User-ID") Long userId){
        return ResponseEntity.ok(activityService.getUserActivities(userId));
    }

    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityResponseDto> getActivity(@PathVariable String activityId){
        return ResponseEntity.ok(activityService.getActivityById(activityId));
    }
}
