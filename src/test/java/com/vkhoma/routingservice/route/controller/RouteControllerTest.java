package com.vkhoma.routingservice.route.controller;

import com.vkhoma.routingservice.config.CacheConfig;
import com.vkhoma.routingservice.config.TestCacheConfig;
import com.vkhoma.routingservice.exception.CountryNotFoundException;
import com.vkhoma.routingservice.exception.RouteNotFoundException;
import com.vkhoma.routingservice.route.service.RouteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = RouteController.class)
@Import(TestCacheConfig.class)
class RouteControllerTest {

    @Autowired
    private WebTestClient webClient;

    @MockitoBean
    private RouteService routeService;

    @Test
    void whenValidCountryCodesThenReturnRoute() {
        List<String> route = List.of("CZE", "AUT", "ITA");

        when(routeService.findLandRoute("CZE", "ITA")).thenReturn(Mono.just(route));

        webClient.get()
                .uri("/routing/CZE/ITA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route").isArray()
                .jsonPath("$.route[0]").isEqualTo("CZE")
                .jsonPath("$.route[1]").isEqualTo("AUT")
                .jsonPath("$.route[2]").isEqualTo("ITA");
    }

    @Test
    void whenInvalidCountryCodeThenReturnBadRequest() {
        when(routeService.findLandRoute("XYZ", "ITA"))
                .thenReturn(Mono.error(new CountryNotFoundException("XYZ")));

        webClient.get()
                .uri("/routing/XYZ/ITA")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("Country XYZ not found");
    }

    @Test
    void whenNoLandRouteThenReturnBadRequest() {
        when(routeService.findLandRoute("CZE", "ITA"))
                .thenReturn(Mono.error(new RouteNotFoundException("CZE", "ITA")));

        webClient.get()
                .uri("/routing/CZE/ITA")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("No land route from CZE to ITA");
    }

}