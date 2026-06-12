package com.example.devsecops;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private final String SONAR_TOKEN = "eb4dc60878f14a5bf98bcfa666f0c5c89961efb9";
    private final String SONAR_URL = "https://sonarcloud.io/api";

    @Bean
    public WebClient.Builder webClientBuilder() {
        final int MAX_BUFFER_SIZE = 10 * 1024 * 1024; 

        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> 
                    configurer.defaultCodecs().maxInMemorySize(MAX_BUFFER_SIZE)
                )
                .build();

        return WebClient.builder()
                .exchangeStrategies(strategies);
    }

    @Bean
    public WebClient sonarWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder
                .baseUrl(SONAR_URL)
                .defaultHeaders(headers -> 
                    headers.setBasicAuth(SONAR_TOKEN, "")
                )
                .build();
    }
}