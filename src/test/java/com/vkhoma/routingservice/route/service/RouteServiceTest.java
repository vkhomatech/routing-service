package com.vkhoma.routingservice.route.service;

import com.vkhoma.routingservice.country.model.Country;
import com.vkhoma.routingservice.country.repository.CountryRepository;
import com.vkhoma.routingservice.exception.CountryNotFoundException;
import com.vkhoma.routingservice.exception.RouteNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private RouteService routeService;

    @Test
    void whenSuccessfulRouteThenFindLandRoute() {
        Country cze = new Country("CZE", List.of("AUT"));
        Country aut = new Country("AUT", List.of("CZE", "ITA"));

        when(countryRepository.containsCountry("CZE")).thenReturn(true);
        when(countryRepository.containsCountry("ITA")).thenReturn(true);

        when(countryRepository.getCountry("CZE")).thenReturn(Optional.of(cze));
        when(countryRepository.getCountry("AUT")).thenReturn(Optional.of(aut));

        StepVerifier.create(routeService.findLandRoute("CZE", "ITA"))
                .expectNext(List.of("CZE", "AUT", "ITA"))
                .verifyComplete();
    }

    @Test
    void whenWrongCountryCodeThenCountryNotFoundException() {
        when(countryRepository.containsCountry("XYZ")).thenReturn(false);

        StepVerifier.create(routeService.findLandRoute("XYZ", "ITA"))
                .expectErrorMatches(throwable ->
                        throwable instanceof CountryNotFoundException &&
                                (throwable).getMessage().equals("Country XYZ not found")
                )
                .verify();
    }

    @Test
    void whenNoLandRouteThenRouteNotFoundException() {
        Country cze = new Country("CZE", List.of());

        when(countryRepository.containsCountry("CZE")).thenReturn(true);
        when(countryRepository.containsCountry("ITA")).thenReturn(true);

        when(countryRepository.getCountry("CZE")).thenReturn(Optional.of(cze));

        StepVerifier.create(routeService.findLandRoute("CZE", "ITA"))
                .expectError(RouteNotFoundException.class)
                .verify();
    }

}