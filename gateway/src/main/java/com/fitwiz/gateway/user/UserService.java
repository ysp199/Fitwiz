package com.fitwiz.gateway.user;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class UserService {
    private final WebClient userServiceWebClient;

    public UserService(WebClient userServiceWebClient) {
        this.userServiceWebClient = userServiceWebClient;
    }

    public Mono<UserResponseDto> registerUser(String accessToken) {
        return userServiceWebClient.post()
                .uri("/internal/users/sync")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(UserResponseDto.class)
                .switchIfEmpty(Mono.error(
                        new IllegalStateException("User Service returned an empty registration response")));

    }

}
