package com.pulse.backend.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulse.backend.external.eonet.EonetResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class EonetClient {

    private static final String EONET_PATH = "/api/v3/events/geojson";

    private final WebClient pulseWebClient;
    private final ObjectMapper objectMapper;

    @Value("${ingest.eonet-limit:100}")
    private int limit;

    public EonetResponse fetchOpenEvents() {
        try {
            log.info("Fetching NASA EONET open events");
                String payload = pulseWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("eonet.gsfc.nasa.gov")
                        .path(EONET_PATH)
                            .queryParam("status", "open")
                            .queryParam("limit", limit)
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                return payload != null ? objectMapper.readValue(payload, EonetResponse.class) : new EonetResponse();
        } catch (Exception e) {
            log.error("Failed to fetch EONET data: {}", rootCause(e).toString());
            return new EonetResponse();
        }
    }

    private static Throwable rootCause(Throwable exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }
}
