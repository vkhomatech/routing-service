package com.vkhoma.routingservice.country.repository;

import com.vkhoma.routingservice.country.model.Country;

import java.util.List;
import java.util.Optional;

public interface CountryRepository {

    void saveAll(List<Country> countries);

    Optional<Country> getCountry(String countryCode);

    boolean containsCountry(String countryCode);

}
