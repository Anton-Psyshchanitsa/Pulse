package com.pulse.backend.client;

import com.pulse.backend.external.nasa.NasaFire;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class NasaFirmsClient {

    private static final String FIRMS_API_URL = "https://firms.modaps.eosdis.nasa.gov/api/area/csv";

    @Value("${nasa.firms.api-key}")
    private String apiKey;

    @Value("${nasa.firms.source}")
    private String source;

    @Value("${nasa.firms.area}")
    private String area;

    @Value("${nasa.firms.day-range}")
    private int dayRange;

    private final WebClient.Builder webClientBuilder;

    public NasaFirmsClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public List<NasaFire> fetchActiveFires() {
        try {
            String url = String.format("%s/%s/%s/%s/%d",
                    FIRMS_API_URL, apiKey, source, area, dayRange);

            log.info("Fetching NASA FIRMS active fires from: {}/{}/{}/{}",
                    FIRMS_API_URL, source, area, dayRange);

            Mono<String> response = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class);

            String csv = response.block();
            return parseCsv(csv);
        } catch (Exception e) {
            log.error("Failed to fetch NASA FIRMS data: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<NasaFire> parseCsv(String csv) {
        if (csv == null || csv.isEmpty()) {
            return Collections.emptyList();
        }

        String[] lines = csv.split("\n");

        if (lines.length < 2) {
            log.warn("No fire data in CSV response");
            return Collections.emptyList();
        }

        List<NasaFire> fires = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].trim().isEmpty()) {
                continue;
            }

            try {
                String[] fields = lines[i].split(",");

                NasaFire fire = new NasaFire();
                fire.setLatitude(Double.parseDouble(fields[0]));
                fire.setLongitude(Double.parseDouble(fields[1]));
                fire.setBrightness(Double.parseDouble(fields[2]));
                fire.setAcqDate(fields[5]);
                fire.setAcqTime(fields[6]);
                fire.setSatellite(fields[7]);
                fire.setConfidence(parseConfidence(fields[9]));

                fires.add(fire);
            } catch (Exception e) {
                log.warn("Failed to parse fire data line {}: {}", i, e.getMessage());
            }
        }

        log.info("Parsed {} active fires from NASA FIRMS", fires.size());
        return fires;
    }

    private Double parseConfidence(String confidenceStr) {
        try {
            return Double.parseDouble(confidenceStr);
        } catch (NumberFormatException e) {
            switch (confidenceStr.trim().toLowerCase()) {
                case "h": return 90.0;
                case "n": return 60.0;
                case "l": return 30.0;
                default: return 50.0;
            }
        }
    }
}