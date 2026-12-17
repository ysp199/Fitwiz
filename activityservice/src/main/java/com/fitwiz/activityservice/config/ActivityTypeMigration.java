package com.fitwiz.activityservice.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@Configuration
public class ActivityTypeMigration {
    @Bean
    ApplicationRunner renameLegacyHitType(MongoTemplate mongoTemplate) {
        return args -> mongoTemplate.updateMulti(
                Query.query(Criteria.where("type").is("HIT")),
                new Update().set("type", "HIIT"),
                "activities");
    }
}
