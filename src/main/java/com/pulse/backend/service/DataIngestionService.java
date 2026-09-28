package com.pulse.backend.service;

import com.pulse.backend.client.NasaFirmsClient;
import com.pulse.backend.client.UsgsClient;
import com.pulse.backend.external.nasa.NasaFire;
import com.pulse.backend.external.usgs.UsgsFeature;
import com.pulse.backend.external.usgs.UsgsResponse;
import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import com.pulse.backend.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataIngestionService {

    private final UsgsClient usgsClient;
    private final NasaFirmsClient nasaFirmsClient;
    private final EventRepository eventRepository;
    private final GeometryFactory geometryFactory;

    @Transactional
    public int ingestUsgsData() {
        UsgsResponse response = usgsClient.fetchEarthquakes();

        if (response.getFeatures() == null || response.getFeatures().isEmpty()) {
            log.warn("No USGS earthquakes found");
            return 0;
        }

        List<Event> events = new ArrayList<>();

        for (UsgsFeature feature : response.getFeatures()) {
            try {
                Event event = new Event();
                event.setType(EventType.EARTHQUAKE);
                event.setTitle(feature.getProperties().getTitle());
                event.setDescription(feature.getProperties().getPlace());

                List<Double> coords = feature.getGeometry().getCoordinates();
                Point location = geometryFactory.createPoint(
                        new Coordinate(coords.get(0), coords.get(1))
                );
                event.setLocation(location);

                event.setTimestamp(Instant.ofEpochMilli(feature.getProperties().getTime()));
                event.setSeverity(calculateEarthquakeSeverity(feature.getProperties().getMag()));
                event.setSource("USGS");
                event.setSourceUrl(feature.getProperties().getUrl());

                events.add(event);
            } catch (Exception e) {
                log.error("Failed to parse USGS earthquake: {}", feature.getId(), e);
            }
        }

        eventRepository.saveAll(events);
        log.info("Ingested {} USGS earthquakes", events.size());

        return events.size();
    }

    @Transactional
    public int ingestNasaFires() {
        List<NasaFire> fires = nasaFirmsClient.fetchActiveFires();

        if (fires.isEmpty()) {
            log.warn("No NASA FIRMS fires found");
            return 0;
        }

        List<Event> events = new ArrayList<>();

        for (NasaFire fire : fires) {
            try {
                Event event = new Event();
                event.setType(EventType.FIRE);
                event.setTitle(String.format("Active Fire Detected (Brightness: %.1fK)", fire.getBrightness()));
                event.setDescription(String.format("Satellite: %s, Confidence: %.0f%%",
                        fire.getSatellite(), fire.getConfidence()));

                Point location = geometryFactory.createPoint(
                        new Coordinate(fire.getLongitude(), fire.getLatitude())
                );
                event.setLocation(location);

                event.setTimestamp(parseFireDateTime(fire.getAcqDate(), fire.getAcqTime()));
                event.setSeverity(calculateFireSeverity(fire.getBrightness(), fire.getConfidence()));
                event.setSource("NASA_FIRMS");
                event.setSourceUrl("https://firms.modaps.eosdis.nasa.gov");

                events.add(event);
            } catch (Exception e) {
                log.error("Failed to parse NASA fire", e);
            }
        }

        eventRepository.saveAll(events);
        log.info("Ingested {} NASA fires", events.size());

        return events.size();
    }

    private Severity calculateEarthquakeSeverity(Double magnitude) {
        if (magnitude == null) {
            return Severity.LOW;
        }

        if (magnitude >= 7.0) {
            return Severity.CRITICAL;
        } else if (magnitude >= 5.0) {
            return Severity.HIGH;
        } else if (magnitude >= 3.0) {
            return Severity.MEDIUM;
        } else {
            return Severity.LOW;
        }
    }

    private Severity calculateFireSeverity(Double brightness, Double confidence) {
        if (brightness == null || confidence == null) {
            return Severity.MEDIUM;
        }

        if (brightness > 400 && confidence > 80) {
            return Severity.CRITICAL;
        } else if (brightness > 350 || confidence > 70) {
            return Severity.HIGH;
        } else if (brightness > 320) {
            return Severity.MEDIUM;
        } else {
            return Severity.LOW;
        }
    }

    private Instant parseFireDateTime(String acqDate, String acqTime) {
        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(acqDate, dateFormatter);

            int hours = Integer.parseInt(acqTime.substring(0, 2));
            int minutes = Integer.parseInt(acqTime.substring(2, 4));

            LocalDateTime dateTime = date.atTime(hours, minutes);
            return dateTime.atZone(ZoneId.of("UTC")).toInstant();
        } catch (Exception e) {
            log.warn("Failed to parse fire date/time: {} {}", acqDate, acqTime);
            return Instant.now();
        }
    }
}