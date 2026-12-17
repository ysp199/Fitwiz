package com.fitwiz.aiservice.controller;

import com.fitwiz.aiservice.model.Recommendation;
import com.fitwiz.aiservice.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }
    @GetMapping("/me")
    public ResponseEntity<List<Recommendation>> getUserRecommendation(@AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(recommendationService.getUserRecommendation(jwt.getTokenValue()));
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<Recommendation> getActivityRecommendation(
            @PathVariable String activityId, @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(recommendationService.getActivityRecommendation(activityId, jwt.getTokenValue()));
    }

    @org.springframework.web.bind.annotation.PostMapping("/activity/{activityId}/retry")
    public ResponseEntity<Recommendation> retryActivityRecommendation(
            @PathVariable String activityId, @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.accepted().body(
                recommendationService.retryActivityRecommendation(activityId, jwt.getTokenValue()));
    }


}
