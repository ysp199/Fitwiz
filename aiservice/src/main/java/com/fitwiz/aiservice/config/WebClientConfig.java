package com.fitwiz.aiservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean("geminiWebClient")
    public WebClient geminiWebClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .responseTimeout(Duration.ofSeconds(30));
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    @Bean("userServiceWebClient")
    public WebClient userServiceWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder.clone().baseUrl("http://USER-SERVICE").build();
    }

    @Bean("activityServiceWebClient")
    public WebClient activityServiceWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder.clone().baseUrl("http://ACTIVITY-SERVICE").build();
    }
}
