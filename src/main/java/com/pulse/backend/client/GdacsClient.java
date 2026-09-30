package com.pulse.backend.client;

import com.pulse.backend.external.gdacs.GdacsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class GdacsClient {

    private static final String GDACS_URL =
            "https://www.gdacs.org/gdacsapi/api/events/geteventlist/SEARCH";

    private final WebClient pulseWebClient;

    public GdacsResponse fetchEvents(String eventType) {
        try {
            log.info("Fetching GDACS events for type {}", eventType);
            GdacsResponse response = pulseWebClient.get()
                    .uri(GDACS_URL + "?eventlist={type}", eventType)
                    .retrieve()
                    .bodyToMono(GdacsResponse.class)
                    .block();
            return response != null ? response : new GdacsResponse();
        } catch (Exception e) {
            log.error("Failed to fetch GDACS data for {}: {}", eventType, e.getMessage());
            return new GdacsResponse();
        }
    }
}
