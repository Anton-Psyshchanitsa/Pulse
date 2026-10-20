package com.pulse.backend.service;

import com.pulse.backend.client.EonetClient;
import com.pulse.backend.client.GdacsClient;
import com.pulse.backend.client.NasaFirmsClient;
import com.pulse.backend.client.UsgsClient;
import com.pulse.backend.external.eonet.EonetCategory;
import com.pulse.backend.external.eonet.EonetEvent;
import com.pulse.backend.external.eonet.EonetFeature;
import com.pulse.backend.external.eonet.EonetGeometry;
import com.pulse.backend.external.eonet.EonetResponse;
import com.pulse.backend.external.gdacs.GdacsFeature;
import com.pulse.backend.external.gdacs.GdacsProperties;
import com.pulse.backend.external.gdacs.GdacsResponse;
import com.pulse.backend.external.nasa.NasaFire;
import com.pulse.backend.external.usgs.UsgsFeature;
import com.pulse.backend.external.usgs.UsgsResponse;
import com.pulse.backend.geo.CoordinateParser;
import com.pulse.backend.geo.GeoFactory;
import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import com.pulse.backend.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataIngestionService {

    public static final String SOURCE_USGS = "USGS";
    public static final String SOURCE_NASA = "NASA_FIRMS";
    public static final String SOURCE_EONET = "EONET";
    public static final String SOURCE_GDACS = "GDACS";

    private final UsgsClient usgsClient;
    private final NasaFirmsClient nasaFirmsClient;
    private final EonetClient eonetClient;
    private final GdacsClient gdacsClient;
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final GeoFactory geoFactory;

    @Value("${ingest.gdacs-types:TC,FL,VO,DR,WF}")
    private String gdacsTypes;

    @Value("${ingest.gdacs-max-age-days:14}")
    private int gdacsMaxAgeDays;

    public Map<String, Integer> ingestAll() {
        Map<String, Integer> result = new LinkedHashMap<>();
        result.put(SOURCE_USGS, ingestUsgsData());
        result.put(SOURCE_NASA, ingestNasaFires());
        result.put(SOURCE_EONET, ingestEonetEvents());
        result.put(SOURCE_GDACS, ingestGdacsEvents());
        return result;
    }

    @Transactional
    public int ingestUsgsData() {
        UsgsResponse response = usgsClient.fetchEarthquakes();
        if (response.getFeatures() == null || response.getFeatures().isEmpty()) {
            log.warn("No USGS earthquakes found");
            return 0;
        }

        List<Event> incoming = new ArrayList<>();
        for (UsgsFeature feature : response.getFeatures()) {
            try {
                if (feature.getGeometry() == null || feature.getGeometry().getCoordinates() == null
                        || feature.getGeometry().getCoordinates().size() < 2
                        || feature.getProperties() == null) {
                    continue;
                }
                List<Double> coords = feature.getGeometry().getCoordinates();
                Event event = new Event();
                event.setSource(SOURCE_USGS);
                event.setSourceEventId(feature.getId() != null ? feature.getId() : coords.get(0) + "," + coords.get(1));
                event.setType(EventType.EARTHQUAKE);
                event.setTitle(truncate(feature.getProperties().getTitle(), 500));
                event.setDescription(feature.getProperties().getPlace());
                event.setLocation(geoFactory.point(coords.get(0), coords.get(1)));
                event.setTimestamp(Instant.ofEpochMilli(feature.getProperties().getTime()));
                event.setSeverity(earthquakeSeverity(feature.getProperties().getMag()));
                event.setSourceUrl(feature.getProperties().getUrl());
                incoming.add(event);
            } catch (Exception e) {
                log.error("Failed to parse USGS earthquake: {}", feature.getId(), e);
            }
        }
        return upsert(SOURCE_USGS, incoming);
    }

    @Transactional
    public int ingestNasaFires() {
        List<NasaFire> fires = nasaFirmsClient.fetchActiveFires();
        if (fires.isEmpty()) {
            log.warn("No NASA FIRMS fires found");
            return 0;
        }

        List<Event> incoming = new ArrayList<>();
        for (NasaFire fire : fires) {
            try {
                Event event = new Event();
                event.setSource(SOURCE_NASA);
                event.setSourceEventId(fireSourceEventId(fire));
                event.setType(EventType.FIRE);
                event.setTitle(String.format(Locale.US, "Active fire (brightness %.1fK)", fire.getBrightness()));
                event.setDescription(String.format(Locale.US, "Satellite: %s, confidence: %.0f%%",
                        fire.getSatellite(), fire.getConfidence()));
                event.setLocation(geoFactory.point(fire.getLongitude(), fire.getLatitude()));
                event.setTimestamp(parseFireDateTime(fire.getAcqDate(), fire.getAcqTime()));
                event.setSeverity(fireSeverity(fire.getBrightness(), fire.getConfidence()));
                event.setSourceUrl("https://firms.modaps.eosdis.nasa.gov");
                incoming.add(event);
            } catch (Exception e) {
                log.error("Failed to parse NASA fire", e);
            }
        }
        return upsert(SOURCE_NASA, incoming);
    }

    @Transactional
    public int ingestEonetEvents() {
        EonetResponse response = eonetClient.fetchOpenEvents();
        if (response.getFeatures() == null || response.getFeatures().isEmpty()) {
            log.warn("No EONET events found");
            return 0;
        }

        List<Event> incoming = new ArrayList<>();
        for (EonetFeature feature : response.getFeatures()) {
            EonetEvent eonetEvent = feature.getProperties();
            try {
                if (eonetEvent == null || feature.getGeometry() == null) {
                    continue;
                }
                List<EonetCategory> categories = eonetEvent.getCategories() == null
                        ? List.of()
                        : eonetEvent.getCategories();
                String categoryId = categories.stream()
                        .map(EonetCategory::getId)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse("unknown");
                if ("earthquakes".equalsIgnoreCase(categoryId)) {
                    continue;
                }

                EonetGeometry geometry = feature.getGeometry();
                double[] lonLat = CoordinateParser.lonLat(geometry.getCoordinates());
                if (lonLat == null) {
                    continue;
                }

                Event event = new Event();
                event.setSource(SOURCE_EONET);
                event.setSourceEventId(eonetEvent.getId());
                event.setType(mapEonetType(categoryId));
                event.setTitle(truncate(eonetEvent.getTitle(), 500));
                String description = eonetEvent.getDescription();
                if (description == null || description.isBlank()) {
                    description = categories.stream()
                            .map(EonetCategory::getTitle)
                            .filter(Objects::nonNull)
                            .collect(Collectors.joining(", "));
                }
                event.setDescription(description);
                event.setLocation(geoFactory.point(lonLat[0], lonLat[1]));
                event.setTimestamp(parseInstant(eonetEvent.getDate()));
                event.setSeverity(eonetSeverity(categoryId));
                event.setSourceUrl(eonetEvent.getLink());
                incoming.add(event);
            } catch (Exception e) {
                log.error("Failed to parse EONET event: {}", eonetEvent != null ? eonetEvent.getId() : null, e);
            }
        }
        return upsert(SOURCE_EONET, incoming);
    }

    @Transactional
    public int ingestGdacsEvents() {
        Instant cutoff = Instant.now().minus(gdacsMaxAgeDays, ChronoUnit.DAYS);
        List<Event> incoming = new ArrayList<>();

        for (String type : gdacsTypes.split(",")) {
            String eventType = type.trim().toUpperCase(Locale.ROOT);
            if (eventType.isEmpty()) {
                continue;
            }
            GdacsResponse response = gdacsClient.fetchEvents(eventType);
            if (response.getFeatures() == null) {
                continue;
            }
            for (GdacsFeature feature : response.getFeatures()) {
                try {
                    Event event = toGdacsEvent(feature, cutoff);
                    if (event != null) {
                        incoming.add(event);
                    }
                } catch (Exception e) {
                    log.error("Failed to parse GDACS feature", e);
                }
            }
        }
        return upsert(SOURCE_GDACS, incoming);
    }

    private Event toGdacsEvent(GdacsFeature feature, Instant cutoff) {
        if (feature.getProperties() == null || feature.getGeometry() == null
                || feature.getGeometry().getCoordinates() == null
                || feature.getGeometry().getCoordinates().size() < 2) {
            return null;
        }
        GdacsProperties props = feature.getProperties();
        Instant timestamp = parseFlexibleDate(props.getFromdate());
        boolean current = "true".equalsIgnoreCase(props.getIscurrent());
        if (!current && timestamp.isBefore(cutoff)) {
            return null;
        }

        List<Double> coords = feature.getGeometry().getCoordinates();
        Event event = new Event();
        event.setSource(SOURCE_GDACS);
        event.setSourceEventId(props.getEventtype() + "-" + props.getEventid());
        event.setType(mapGdacsType(props.getEventtype()));
        event.setTitle(truncate(firstNonBlank(props.getName(), props.getDescription(), "GDACS event"), 500));
        event.setDescription(firstNonBlank(props.getHtmldescription(), props.getDescription()));
        event.setLocation(geoFactory.point(coords.get(0), coords.get(1)));
        event.setCountry(truncate(props.getCountry(), 100));
        event.setTimestamp(timestamp);
        event.setSeverity(gdacsSeverity(props.getAlertlevel()));
        if (props.getUrl() != null) {
            event.setSourceUrl(props.getUrl().getReport());
        }
        return event;
    }

    private int upsert(String source, List<Event> incoming) {
        if (incoming.isEmpty()) {
            return 0;
        }
        Map<String, Event> candidatesById = incoming.stream()
            .filter(event -> event.getSourceEventId() != null && !event.getSourceEventId().isBlank())
            .collect(Collectors.toMap(
                Event::getSourceEventId,
                Function.identity(),
                (first, duplicate) -> duplicate,
                LinkedHashMap::new
            ));
        if (candidatesById.isEmpty()) {
            return 0;
        }

        List<String> ids = new ArrayList<>(candidatesById.keySet());
        Map<String, Event> existing = eventRepository.findBySourceAndSourceEventIdIn(source, ids)
                .stream()
                .collect(Collectors.toMap(Event::getSourceEventId, Function.identity()));

        List<Event> toSave = new ArrayList<>();
        for (Event candidate : candidatesById.values()) {
            Event current = existing.get(candidate.getSourceEventId());
            if (current == null) {
                toSave.add(candidate);
            } else {
                eventMapper.copyUpdatableFields(current, candidate);
                toSave.add(current);
            }
        }
        eventRepository.saveAll(toSave);
        log.info("Upserted {} {} events", toSave.size(), source);
        return toSave.size();
    }

    static EventType mapEonetType(String categoryId) {
        if (categoryId == null) {
            return EventType.OTHER;
        }
        return switch (categoryId.toLowerCase(Locale.ROOT)) {
            case "wildfires" -> EventType.FIRE;
            case "severestorms", "floods", "drought", "landslides" -> EventType.HUMANITARIAN;
            case "manmade" -> EventType.OTHER;
            default -> EventType.OTHER;
        };
    }

    static EventType mapGdacsType(String eventType) {
        if (eventType == null) {
            return EventType.HUMANITARIAN;
        }
        return switch (eventType.toUpperCase(Locale.ROOT)) {
            case "EQ" -> EventType.EARTHQUAKE;
            case "WF" -> EventType.FIRE;
            case "TC", "FL", "DR", "VO" -> EventType.HUMANITARIAN;
            default -> EventType.OTHER;
        };
    }

    static Severity earthquakeSeverity(Double magnitude) {
        if (magnitude == null) {
            return Severity.LOW;
        }
        if (magnitude >= 7.0) {
            return Severity.CRITICAL;
        }
        if (magnitude >= 5.0) {
            return Severity.HIGH;
        }
        if (magnitude >= 3.0) {
            return Severity.MEDIUM;
        }
        return Severity.LOW;
    }

    static Severity fireSeverity(Double brightness, Double confidence) {
        if (brightness == null || confidence == null) {
            return Severity.MEDIUM;
        }
        if (brightness > 400 && confidence > 80) {
            return Severity.CRITICAL;
        }
        if (brightness > 350 || confidence > 70) {
            return Severity.HIGH;
        }
        if (brightness > 320) {
            return Severity.MEDIUM;
        }
        return Severity.LOW;
    }

    static Severity eonetSeverity(String categoryId) {
        if (categoryId == null) {
            return Severity.MEDIUM;
        }
        return switch (categoryId.toLowerCase(Locale.ROOT)) {
            case "wildfires", "severestorms", "volcanoes" -> Severity.HIGH;
            case "floods", "drought" -> Severity.MEDIUM;
            default -> Severity.MEDIUM;
        };
    }

    static Severity gdacsSeverity(String alertLevel) {
        if (alertLevel == null) {
            return Severity.MEDIUM;
        }
        return switch (alertLevel.toLowerCase(Locale.ROOT)) {
            case "red" -> Severity.CRITICAL;
            case "orange" -> Severity.HIGH;
            case "green" -> Severity.MEDIUM;
            default -> Severity.LOW;
        };
    }

    static String fireSourceEventId(NasaFire fire) {
        return String.format(Locale.US, "%.5f:%.5f:%s:%s:%s",
                fire.getLatitude(), fire.getLongitude(), fire.getAcqDate(), fire.getAcqTime(), fire.getSatellite());
    }

    static Instant parseFireDateTime(String acqDate, String acqTime) {
        try {
            LocalDate date = LocalDate.parse(acqDate, DateTimeFormatter.ISO_LOCAL_DATE);
            String time = NasaFirmsClient.normalizeTime(acqTime);
            int hours = Integer.parseInt(time.substring(0, 2));
            int minutes = Integer.parseInt(time.substring(2, 4));
            return date.atTime(hours, minutes).toInstant(ZoneOffset.UTC);
        } catch (Exception e) {
            return Instant.now();
        }
    }

    static Instant parseInstant(String value) {
        if (value == null || value.isBlank()) {
            return Instant.now();
        }
        try {
            return Instant.parse(value);
        } catch (Exception e) {
            return parseFlexibleDate(value);
        }
    }

    static Instant parseFlexibleDate(String value) {
        if (value == null || value.isBlank()) {
            return Instant.now();
        }
        try {
            if (value.endsWith("Z") || value.contains("+")) {
                return Instant.parse(value);
            }
            return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toInstant(ZoneOffset.UTC);
        } catch (Exception e) {
            return Instant.now();
        }
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
