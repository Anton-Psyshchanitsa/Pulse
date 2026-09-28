package com.pulse.backend.client;

import com.pulse.backend.external.usgs.UsgsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class UsgsClient {

    private static final String USGS_API_URL = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson";

    private final WebClient.Builder webClientBuilder;

    public UsgsResponse fetchEarthquakes() {
        try {
            log.info("Fetching USGS earthquakes");

            Mono<UsgsResponse> response = webClientBuilder.build()
                    .get()
                    .uri(USGS_API_URL)
                    .retrieve()
                    .bodyToMono(UsgsResponse.class);

            return response.block();
        } catch (Exception e) {
            log.error("Failed to fetch USGS data", e);
            return new UsgsResponse();
        }
    }
}