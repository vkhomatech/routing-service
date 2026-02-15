package com.vkhoma.routingservice.country.client;

import com.vkhoma.routingservice.config.CountryApiProperties;
import com.vkhoma.routingservice.country.model.Country;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class CountryApiClient {
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final CountryApiProperties countryApiProperties;

    public CountryApiClient(
            WebClient webClient,
            ObjectMapper objectMapper,
            CountryApiProperties countryApiProperties) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
        this.countryApiProperties = countryApiProperties;
    }

    public Mono<List<Country>> fetchCountries() {
        return webClient.get()
                .uri(countryApiProperties.uri())
                .retrieve()
                .bodyToMono(String.class)
                .map(json -> objectMapper.readValue(json, new TypeReference<>() {
                }));
    }

}