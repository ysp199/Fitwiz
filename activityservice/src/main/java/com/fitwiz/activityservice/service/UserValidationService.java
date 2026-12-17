package com.fitwiz.activityservice.service;

import com.fitwiz.activityservice.dto.InternalUserDto;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class UserValidationService {
    private final WebClient userServiceWebClient;

    public UserValidationService(WebClient userServiceWebClient) {
        this.userServiceWebClient = userServiceWebClient;
    }

    public Long getAuthenticatedUserId(String accessToken){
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
}
