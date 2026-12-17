package com.fitwiz.aiservice.service;

import com.fitwiz.aiservice.exception.ActivityNotFoundException;
import com.fitwiz.aiservice.exception.RecommendationNotFoundException;
import com.fitwiz.aiservice.model.Activity;
import com.fitwiz.aiservice.model.AnalysisStatus;
import com.fitwiz.aiservice.model.InternalUserDto;
import com.fitwiz.aiservice.model.Recommendation;
import com.fitwiz.aiservice.repository.RecommendationRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecommendationService {
    private final RecommendationRepository recommendationRepository;
    private final WebClient userServiceWebClient;
    private final WebClient activityServiceWebClient;
    private final RabbitTemplate rabbitTemplate;

    @Value("${activity.rabbitmq.exchange}")
    private String activityExchange;

    @Value("${activity.rabbitmq.routing-key}")
    private String activityRoutingKey;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            @Qualifier("userServiceWebClient") WebClient userServiceWebClient,
            @Qualifier("activityServiceWebClient") WebClient activityServiceWebClient,
            RabbitTemplate rabbitTemplate) {
        this.recommendationRepository = recommendationRepository;
        this.userServiceWebClient = userServiceWebClient;
        this.activityServiceWebClient = activityServiceWebClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Recommendation> getUserRecommendation(String accessToken) {
        Long userId = resolveUserId(accessToken);
        return recommendationRepository.findByUserId(userId);
    }

    public Recommendation getActivityRecommendation(String activityId, String accessToken) {
        Long userId = resolveUserId(accessToken);
        Activity activity = getOwnedActivity(activityId, accessToken);
        if (!userId.equals(activity.getUserId())) {
            throw new ActivityNotFoundException(activityId);
        }

        return recommendationRepository.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> new RecommendationNotFoundException(activityId));
    }

    public Recommendation retryActivityRecommendation(String activityId, String accessToken) {
        Long userId = resolveUserId(accessToken);
        Activity activity = getOwnedActivity(activityId, accessToken);
        if (!userId.equals(activity.getUserId())) {
            throw new ActivityNotFoundException(activityId);
        }

        var existing = recommendationRepository.findByActivityIdAndUserId(activityId, userId);
        if (existing.isPresent() && existing.get().getStatus() != AnalysisStatus.FAILED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a failed analysis can be retried");
        }

        Recommendation recommendation = existing.orElseGet(() -> Recommendation.builder()
                        .activityId(activityId)
                        .userId(userId)
                        .activityType(activity.getType())
                        .createdAt(LocalDateTime.now())
                        .build());
        recommendation.setStatus(AnalysisStatus.PENDING);
        recommendationRepository.save(recommendation);
        try {
            rabbitTemplate.convertAndSend(activityExchange, activityRoutingKey, activity);
            return recommendation;
        } catch (RuntimeException exception) {
            recommendation.setStatus(AnalysisStatus.FAILED);
            recommendationRepository.save(recommendation);
            throw exception;
        }
    }

    private Long resolveUserId(String accessToken) {
        InternalUserDto user = userServiceWebClient.get()
                .uri("/internal/users/me")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(InternalUserDto.class)
                .block();
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("User Service returned no local user ID");
        }
        return user.getId();
    }

    private Activity getOwnedActivity(String activityId, String accessToken) {
        Activity activity = activityServiceWebClient.get()
                .uri("/api/activities/{activityId}", activityId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        response -> Mono.error(new ActivityNotFoundException(activityId)))
                .bodyToMono(Activity.class)
                .block();
        if (activity == null) throw new ActivityNotFoundException(activityId);
        return activity;
    }
}
