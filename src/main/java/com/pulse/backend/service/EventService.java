package com.pulse.backend.service;

import com.pulse.backend.dto.EventDTO;
import com.pulse.backend.dto.EventStatsDTO;
import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import com.pulse.backend.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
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
    public List<EventDTO> getAllEvents(int hours) {
        Instant since = Instant.now().minus(hours, ChronoUnit.HOURS);
        return eventRepository.findByTimestampAfterOrderByTimestampDesc(since)
                .stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<EventDTO> getEventById(Long id) {
        return eventRepository.findById(id)
                .map(eventMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<EventDTO> searchEvents(String keyword) {
        return eventRepository.searchByKeyword(keyword)
                .stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getEventsByType(EventType type) {
        return eventRepository.findByTypeOrderByTimestampDesc(type)
                .stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getEventsBySeverity(Severity severity) {
        return eventRepository.findBySeverityOrderByTimestampDesc(severity)
                .stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventStatsDTO getStats(int hours) {
        Instant since = Instant.now().minus(hours, ChronoUnit.HOURS);
        List<Event> events = eventRepository.findByTimestampAfterOrderByTimestampDesc(since);

        Map<String, Long> eventsByType = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getType().name(),
                        Collectors.counting()
                ));

        Map<String, Long> eventsBySeverity = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getSeverity().name(),
                        Collectors.counting()
                ));

        Map<String, Long> eventsByCountry = events.stream()
                .filter(e -> e.getCountry() != null)
                .collect(Collectors.groupingBy(
                        Event::getCountry,
                        Collectors.counting()
                ));

        return EventStatsDTO.builder()
                .totalEvents((long) events.size())
                .eventsByType(eventsByType)
                .eventsBySeverity(eventsBySeverity)
                .eventsByCountry(eventsByCountry)
                .build();
    }

    @Transactional
    public EventDTO createEvent(EventDTO eventDTO) {
        Event event = eventMapper.toEntity(eventDTO);
        Event savedEvent = eventRepository.save(event);
        log.info("Created event: {}", savedEvent.getId());
        return eventMapper.toDTO(savedEvent);
    }
}