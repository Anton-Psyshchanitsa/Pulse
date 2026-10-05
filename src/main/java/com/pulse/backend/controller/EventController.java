package com.pulse.backend.controller;

import com.pulse.backend.dto.EventDTO;
import com.pulse.backend.dto.EventStatsDTO;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import com.pulse.backend.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;

    @GetMapping("/api/events")
    public ResponseEntity<List<EventDTO>> getAllEvents(
            @RequestParam(required = false, defaultValue = "24") int hours,
            @RequestParam(required = false) String types,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(eventService.getEvents(hours, types, severity, q));
    }

    @GetMapping("/api/events/area")
    public ResponseEntity<List<EventDTO>> getEventsInArea(
            @RequestParam double minLat,
            @RequestParam double maxLat,
            @RequestParam double minLon,
            @RequestParam double maxLon,
            @RequestParam(required = false, defaultValue = "24") int hours
    ) {
        return ResponseEntity.ok(eventService.getEventsInArea(minLat, maxLat, minLon, maxLon, hours));
    }

    @GetMapping("/api/events/search")
    public ResponseEntity<List<EventDTO>> searchEvents(
            @RequestParam String q,
            @RequestParam(required = false, defaultValue = "48") int hours
    ) {
        return ResponseEntity.ok(eventService.searchEvents(q, hours));
    }

    @GetMapping("/api/events/type/{type}")
    public ResponseEntity<List<EventDTO>> getEventsByType(@PathVariable EventType type) {
        return ResponseEntity.ok(eventService.getEventsByType(type));
    }

    @GetMapping("/api/events/severity/{severity}")
    public ResponseEntity<List<EventDTO>> getEventsBySeverity(@PathVariable Severity severity) {
        return ResponseEntity.ok(eventService.getEventsBySeverity(severity));
    }

    @GetMapping({"/api/events/stats", "/api/stats"})
    public ResponseEntity<EventStatsDTO> getStats(
            @RequestParam(required = false, defaultValue = "24") int hours
    ) {
        return ResponseEntity.ok(eventService.getStats(hours));
    }

    @GetMapping("/api/events/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        return eventService.getEventById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/events")
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
        return ResponseEntity.ok(eventService.createEvent(eventDTO));
    }
}
