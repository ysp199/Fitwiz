package com.fitwiz.aiservice.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@Configuration
public class RecommendationTypeMigration {
    @Bean
    ApplicationRunner renameLegacyRecommendationType(MongoTemplate mongoTemplate) {
        return args -> mongoTemplate.updateMulti(
                Query.query(Criteria.where("activityType").is("HIT")),
                new Update().set("activityType", "HIIT"),
                "recommendations");
    }
}
