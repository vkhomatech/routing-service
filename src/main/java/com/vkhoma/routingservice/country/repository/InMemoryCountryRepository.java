package com.vkhoma.routingservice.country.repository;

import com.vkhoma.routingservice.country.model.Country;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryCountryRepository implements CountryRepository {

    private final Map<String, Country> countryMap = new ConcurrentHashMap<>();

    @Override
    public void saveAll(List<Country> countries) {
        this.countryMap.clear();
        this.countryMap.putAll(countries.stream()
                .collect(Collectors.toMap(Country::cca3, c -> c)));
    }

    @Override
    public Optional<Country> getCountry(String countryCode) {
        return Optional.ofNullable(countryMap.get(countryCode));
    }

    @Override
    public boolean containsCountry(String countryCode) {
        return countryMap.containsKey(countryCode);
    }

}
