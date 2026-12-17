package com.fitwiz.activityservice.service;

import com.fitwiz.activityservice.model.ActivityAnalysisStatus;
import com.fitwiz.activityservice.repository.ActivityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PendingActivityPublisher {
    private final ActivityRepository activityRepository;
    private final ActivityService activityService;

    public PendingActivityPublisher(ActivityRepository activityRepository, ActivityService activityService) {
        this.activityRepository = activityRepository;
        this.activityService = activityService;
    }

    @Scheduled(fixedDelayString = "${activity.outbox.poll-interval:10000}")
    public void republishPendingActivities() {
        activityRepository.findTop100ByAnalysisStatusOrderByCreatedAtAsc(ActivityAnalysisStatus.PENDING)
                .forEach(activityService::publishIfPending);
    }
}
