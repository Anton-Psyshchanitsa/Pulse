package com.pulse.backend.client;

import com.pulse.backend.external.nasa.NasaFire;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

    @Value("${nasa.firms.max-events:800}")
    private int maxEvents;

    @Value("${nasa.firms.min-confidence:70}")
    private double minConfidence;

    @Value("${nasa.firms.min-brightness:330}")
    private double minBrightness;

    private final WebClient pulseWebClient;

    public NasaFirmsClient(WebClient pulseWebClient) {
        this.pulseWebClient = pulseWebClient;
    }

    public List<NasaFire> fetchActiveFires() {
        try {
            String url = String.format("%s/%s/%s/%s/%d",
                    FIRMS_API_URL, apiKey, source, area, dayRange);

            log.info("Fetching NASA FIRMS fires ({}/{}/{})", source, area, dayRange);

            String csv = pulseWebClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return parseCsv(csv);
        } catch (Exception e) {
            log.error("Failed to fetch NASA FIRMS data: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    List<NasaFire> parseCsv(String csv) {
        if (csv == null || csv.isBlank() || csv.toLowerCase().contains("invalid")) {
            log.warn("NASA FIRMS returned empty or invalid payload");
            return Collections.emptyList();
        }

        String[] lines = csv.split("\\R");
        if (lines.length < 2) {
            return Collections.emptyList();
        }

        List<NasaFire> fires = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) {
                continue;
            }
            try {
                String[] fields = lines[i].split(",");
                if (fields.length < 10) {
                    continue;
                }

                NasaFire fire = new NasaFire();
                fire.setLatitude(Double.parseDouble(fields[0].trim()));
                fire.setLongitude(Double.parseDouble(fields[1].trim()));
                fire.setBrightness(Double.parseDouble(fields[2].trim()));
                fire.setAcqDate(fields[5].trim());
                fire.setAcqTime(normalizeTime(fields[6].trim()));
                fire.setSatellite(fields[7].trim());
                fire.setConfidence(parseConfidence(fields[9]));

                if (fire.getConfidence() < minConfidence && fire.getBrightness() < minBrightness) {
                    continue;
                }
                fires.add(fire);
            } catch (Exception e) {
                log.debug("Failed to parse FIRMS line {}: {}", i, e.getMessage());
            }
        }

        fires.sort(Comparator.comparing(NasaFire::getBrightness, Comparator.nullsLast(Comparator.reverseOrder())));
        if (fires.size() > maxEvents) {
            fires = new ArrayList<>(fires.subList(0, maxEvents));
        }

        log.info("Parsed {} NASA FIRMS fires after filters", fires.size());
        return fires;
    }

    public static String normalizeTime(String acqTime) {
        String digits = acqTime.replaceAll("\\D", "");
        if (digits.isEmpty()) {
            return "0000";
        }
        return ("0000" + digits).substring(digits.length());
    }

    private Double parseConfidence(String confidenceStr) {
        try {
            return Double.parseDouble(confidenceStr.trim());
        } catch (NumberFormatException e) {
            return switch (confidenceStr.trim().toLowerCase()) {
                case "h", "high" -> 90.0;
                case "n", "nominal" -> 60.0;
                case "l", "low" -> 30.0;
                default -> 50.0;
            };
        }
    }
}
