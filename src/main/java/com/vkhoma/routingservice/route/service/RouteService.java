package com.vkhoma.routingservice.route.service;

import com.vkhoma.routingservice.country.model.Country;
import com.vkhoma.routingservice.country.repository.CountryRepository;
import com.vkhoma.routingservice.exception.CountryNotFoundException;
import com.vkhoma.routingservice.exception.RouteNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class RouteService {
    private static final Logger log = LoggerFactory.getLogger(RouteService.class);

    private final CountryRepository countryRepository;

    public RouteService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Cacheable(value = "landRoutes", key = "#originCountryCode + '-' + #destinationCountryCode")
    public Mono<List<String>> findLandRoute(String originCountryCode, String destinationCountryCode) {
        log.info("Computing land route from {} to {}", originCountryCode, destinationCountryCode);

        return Mono.fromSupplier(() -> {

            validateCountryExists(originCountryCode);
            validateCountryExists(destinationCountryCode);

            if (originCountryCode.equals(destinationCountryCode)) {
                return List.of(originCountryCode);
            }

            Map<String, String> cameFromMap = buildTraversalMap(originCountryCode, destinationCountryCode);

            if (!cameFromMap.containsKey(destinationCountryCode)) {
                log.warn("No land route from {} to {}", originCountryCode, destinationCountryCode);
                throw new RouteNotFoundException(originCountryCode, destinationCountryCode);
            }

            List<String> route = reconstructRoute(destinationCountryCode, cameFromMap);
            log.info("Route computed from {} to {} ({} borders): {}", originCountryCode, destinationCountryCode, route.size() - 1, route);

            return route;
        });
    }

    private void validateCountryExists(String countryCode) {
        if (!countryRepository.containsCountry(countryCode)) {
            log.warn("Country not found: {}", countryCode);
            throw new CountryNotFoundException(countryCode);
        }
    }

    private Map<String, String> buildTraversalMap(String originCountryCode, String destinationCountryCode) {
        Map<String, String> cameFromMap = new HashMap<>();
        Queue<String> toVisit = new ArrayDeque<>();
        Set<String> visitedCountries = new HashSet<>();

        toVisit.add(originCountryCode);
        visitedCountries.add(originCountryCode);

        while (!toVisit.isEmpty()) {
            String currentCountryCode = toVisit.poll();

            if (currentCountryCode.equals(destinationCountryCode)) {
                break;
            }

            countryRepository.getCountry(currentCountryCode)
                    .map(Country::borders)
                    .orElse(List.of())
                    .forEach(neighborCountryCode -> {
                        if (visitedCountries.add(neighborCountryCode)) {
                            cameFromMap.put(neighborCountryCode, currentCountryCode);
                            toVisit.add(neighborCountryCode);
                        }
                    });
        }

        return cameFromMap;
    }

    private List<String> reconstructRoute(String destination, Map<String, String> cameFrom) {
        return Stream.iterate(destination, Objects::nonNull, cameFrom::get)
                .collect(Collectors.toCollection(ArrayList::new))
                .stream()
                .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                    Collections.reverse(list);
                    return list;
                }));
    }

}
