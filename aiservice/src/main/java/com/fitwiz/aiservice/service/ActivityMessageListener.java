package com.fitwiz.aiservice.service;

import com.fitwiz.aiservice.model.Activity;
import com.fitwiz.aiservice.model.Recommendation;
import com.fitwiz.aiservice.repository.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
//listener that will listen all the message posted in the queue
public class ActivityMessageListener {

    private final RecommendationRepository recommendationRepository;

    private final ActivityAIService activityAIService;

    public ActivityMessageListener(ActivityAIService activityAIService, RecommendationRepository recommendationRepository) {
        this.activityAIService = activityAIService;
        this.recommendationRepository = recommendationRepository;
    }

    @RabbitListener(queues = "${activity.rabbitmq.queue}")
    public void processActivity(Activity activity){
        log.info("Received activity for processing: {}", activity.getId());
        Recommendation recommendation = activityAIService.generateRecommendation(activity);
        recommendationRepository.findByActivityId(activity.getId())
                .ifPresent(existing -> recommendation.setId(existing.getId()));
        recommendationRepository.save(recommendation);
    }
}
