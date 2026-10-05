package com.pulse.backend.client;

import com.pulse.backend.external.usgs.UsgsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class UsgsClient {

    private final WebClient pulseWebClient;

    @Value("${ingest.usgs-feed}")
    private String usgsFeed;

    public UsgsResponse fetchEarthquakes() {
        try {
            log.info("Fetching USGS earthquakes from {}", usgsFeed);
            UsgsResponse response = pulseWebClient.get()
                    .uri(usgsFeed)
                    .retrieve()
                    .bodyToMono(UsgsResponse.class)
                    .block();
            return response != null ? response : new UsgsResponse();
        } catch (Exception e) {
            log.error("Failed to fetch USGS data: {}", e.getMessage());
            return new UsgsResponse();
        }
    }
}
