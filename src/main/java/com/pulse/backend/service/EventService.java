package com.pulse.backend.service;

import com.pulse.backend.dto.EventDTO;
import com.pulse.backend.dto.EventStatsDTO;
import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import com.pulse.backend.repository.EventRepository;
import com.pulse.backend.repository.EventSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Transactional(readOnly = true)
    public List<EventDTO> getEvents(int hours, String types, Severity severity, String query) {
        Instant since = Instant.now().minus(hours, ChronoUnit.HOURS);
        Specification<Event> spec = Specification
                .where(EventSpecifications.timestampAfter(since))
                .and(EventSpecifications.typesIn(parseTypes(types)))
                .and(EventSpecifications.severityEquals(severity))
                .and(EventSpecifications.keyword(query));

        return eventRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "timestamp"))
                .stream()
                .map(eventMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<EventDTO> getEventById(Long id) {
        return eventRepository.findById(id).map(eventMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<EventDTO> searchEvents(String keyword, int hours) {
        return getEvents(hours, null, null, keyword);
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getEventsByType(EventType type) {
        return eventRepository.findByTypeOrderByTimestampDesc(type)
                .stream()
                .map(eventMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getEventsBySeverity(Severity severity) {
        return eventRepository.findBySeverityOrderByTimestampDesc(severity)
                .stream()
                .map(eventMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getEventsInArea(double minLat, double maxLat, double minLon, double maxLon, int hours) {
        Instant since = Instant.now().minus(hours, ChronoUnit.HOURS);
        return eventRepository.findInBoundingBox(minLat, maxLat, minLon, maxLon, since)
                .stream()
                .map(eventMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventStatsDTO getStats(int hours) {
        List<EventDTO> events = getEvents(hours, null, null, null);

        Map<String, Long> eventsByType = events.stream()
                .collect(Collectors.groupingBy(e -> e.getType().name(), Collectors.counting()));
        Map<String, Long> eventsBySeverity = events.stream()
                .collect(Collectors.groupingBy(e -> e.getSeverity().name(), Collectors.counting()));
        Map<String, Long> eventsByCountry = events.stream()
                .filter(e -> e.getCountry() != null && !e.getCountry().isBlank())
                .collect(Collectors.groupingBy(EventDTO::getCountry, Collectors.counting()));

        return EventStatsDTO.builder()
                .totalEvents((long) events.size())
                .eventsByType(eventsByType)
                .eventsBySeverity(eventsBySeverity)
                .eventsByCountry(eventsByCountry)
                .build();
    }

    @Transactional
    public EventDTO createEvent(EventDTO eventDTO) {
        if (eventDTO.getLatitude() == null || eventDTO.getLongitude() == null) {
            throw new IllegalArgumentException("latitude and longitude are required");
        }
        if (eventDTO.getTitle() == null || eventDTO.getTitle().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (eventDTO.getType() == null || eventDTO.getSeverity() == null) {
            throw new IllegalArgumentException("type and severity are required");
        }
        if (eventDTO.getTimestamp() == null) {
            eventDTO.setTimestamp(Instant.now());
        }
        Event saved = eventRepository.save(eventMapper.toEntity(eventDTO));
        log.info("Created event {}", saved.getId());
        return eventMapper.toDTO(saved);
    }

    private List<EventType> parseTypes(String types) {
        if (types == null || types.isBlank()) {
            return List.of();
        }
        return Arrays.stream(types.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(value -> EventType.valueOf(value.toUpperCase(Locale.ROOT)))
                .toList();
    }
}
