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
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<List<EventDTO>> getAllEvents(
            @RequestParam(required = false, defaultValue = "24") int hours
    ) {
        List<EventDTO> events = eventService.getAllEvents(hours);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        return eventService.getEventById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventDTO>> searchEvents(@RequestParam String q) {
        List<EventDTO> events = eventService.searchEvents(q);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<EventDTO>> getEventsByType(@PathVariable EventType type) {
        List<EventDTO> events = eventService.getEventsByType(type);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<EventDTO>> getEventsBySeverity(@PathVariable Severity severity) {
        List<EventDTO> events = eventService.getEventsBySeverity(severity);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/stats")
    public ResponseEntity<EventStatsDTO> getStats(
            @RequestParam(required = false, defaultValue = "24") int hours
    ) {
        EventStatsDTO stats = eventService.getStats(hours);
        return ResponseEntity.ok(stats);
    }

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
        EventDTO created = eventService.createEvent(eventDTO);
        return ResponseEntity.ok(created);
    }
}