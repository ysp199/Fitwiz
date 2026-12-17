package com.fitwiz.activityservice.repository;

import com.fitwiz.activityservice.model.Activity;
import com.fitwiz.activityservice.model.ActivityAnalysisStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends MongoRepository<Activity, String> {
    List<Activity> findByUserId(Long userId);
    Optional<Activity> findByIdAndUserId(String id, Long userId);
    List<Activity> findTop100ByAnalysisStatusOrderByCreatedAtAsc(ActivityAnalysisStatus status);
}
