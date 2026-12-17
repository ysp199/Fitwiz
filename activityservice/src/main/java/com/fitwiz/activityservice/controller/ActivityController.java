package com.fitwiz.activityservice.controller;

import com.fitwiz.activityservice.dto.ActivityRequestDto;
import com.fitwiz.activityservice.dto.ActivityResponseDto;
import com.fitwiz.activityservice.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ActivityRequestDto activityRequestDto){
        return ResponseEntity.ok(activityService.trackActivity(activityRequestDto, jwt.getTokenValue()));
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponseDto>> getUserActivities(@AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(activityService.getUserActivities(jwt.getTokenValue()));
    }

    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityResponseDto> getActivity(
            @PathVariable String activityId,
            @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(activityService.getActivityById(activityId, jwt.getTokenValue()));
    }
}
