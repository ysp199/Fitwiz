package com.fitwiz.aiservice.service;

import com.fitwiz.aiservice.exception.ActivityNotFoundException;
import com.fitwiz.aiservice.exception.RecommendationNotFoundException;
import com.fitwiz.aiservice.exception.UserNotFoundException;
import com.fitwiz.aiservice.model.Recommendation;
import com.fitwiz.aiservice.repository.RecommendationRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class RecommendationService {
    private final RecommendationRepository recommendationRepository;
    private final WebClient userServiceWebClient;
    private final WebClient activityServiceWebClient;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            @Qualifier("userServiceWebClient") WebClient userServiceWebClient,
            @Qualifier("activityServiceWebClient") WebClient activityServiceWebClient) {
        this.recommendationRepository = recommendationRepository;
        this.userServiceWebClient = userServiceWebClient;
        this.activityServiceWebClient = activityServiceWebClient;
    }

    public List<Recommendation> getUserRecommendation(Long userId) {
        Boolean userExists = userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        if (!Boolean.TRUE.equals(userExists)) {
            throw new UserNotFoundException(userId);
        }

        return recommendationRepository.findByUserId(userId);
    }

    public Recommendation getActivityRecommendation(String activityId) {
        activityServiceWebClient.get()
                .uri("/api/activities/{activityId}", activityId)
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        response -> Mono.error(new ActivityNotFoundException(activityId)))
                .toBodilessEntity()
                .block();

        return recommendationRepository.findByActivityId(activityId)
                .orElseThrow(() -> new RecommendationNotFoundException(activityId));
    }
}
