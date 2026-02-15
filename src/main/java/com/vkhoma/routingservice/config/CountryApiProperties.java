package com.vkhoma.routingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.countries")
public record CountryApiProperties(String uri) {
}
