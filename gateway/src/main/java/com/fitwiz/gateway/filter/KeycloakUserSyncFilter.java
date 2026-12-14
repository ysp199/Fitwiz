package com.fitwiz.gateway.filter;

import com.fitwiz.gateway.user.UserResponseDto;
import com.fitwiz.gateway.user.UserService;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class KeycloakUserSyncFilter implements GlobalFilter {
    private final UserService userService;

    public KeycloakUserSyncFilter(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> securityContext.getAuthentication())
                .ofType(JwtAuthenticationToken.class)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid Keycloak access token is required")))
                .flatMap(authentication -> userService.registerUser(
                                authentication.getToken().getTokenValue())
                        .flatMap(user -> forwardWithInternalUserId(exchange, chain, user)));
    }

    private Mono<Void> forwardWithInternalUserId(
            ServerWebExchange exchange,
            GatewayFilterChain chain,
            UserResponseDto user) {
        if (user == null || user.getId() == null) {
            return Mono.error(new IllegalStateException(
                    "User Service returned a profile without an internal user ID"));
        }

        var request = exchange.getRequest().mutate()
                .headers(headers -> headers.set("X-User-ID", user.getId().toString()))
                .build();

        return chain.filter(exchange.mutate().request(request).build());
    }
}
