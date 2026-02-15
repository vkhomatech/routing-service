package com.vkhoma.routingservice.country.init;

import com.vkhoma.routingservice.country.client.CountryApiClient;
import com.vkhoma.routingservice.country.repository.CountryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CountryRepositoryInitializer {
    private static final Logger log = LoggerFactory.getLogger(CountryRepositoryInitializer.class);

    private final CountryApiClient countryApiClient;
    private final CountryRepository countryRepository;

    public CountryRepositoryInitializer(CountryApiClient countryApiClient, CountryRepository countryRepository) {
        this.countryApiClient = countryApiClient;
        this.countryRepository = countryRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadData() {
        countryApiClient.fetchCountries()
                .doOnNext(countryRepository::saveAll)
                .doOnSuccess(list -> log.info("Country data loaded successfully"))
                .doOnError(ex -> log.error("Failed to load country data", ex))
                .subscribe();
    }

}
