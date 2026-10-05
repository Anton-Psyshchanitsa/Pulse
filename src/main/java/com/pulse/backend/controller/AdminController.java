package com.pulse.backend.controller;

import com.pulse.backend.service.DataIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final DataIngestionService dataIngestionService;

    @PostMapping("/ingest/all")
    public ResponseEntity<Map<String, Object>> ingestAll() {
        Map<String, Integer> counts = dataIngestionService.ingestAll();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "ingested", counts
        ));
    }

    @PostMapping("/ingest/usgs")
    public ResponseEntity<Map<String, Object>> ingestUsgs() {
        return ingest("USGS", dataIngestionService.ingestUsgsData());
    }

    @PostMapping("/ingest/nasa")
    public ResponseEntity<Map<String, Object>> ingestNasa() {
        return ingest("NASA_FIRMS", dataIngestionService.ingestNasaFires());
    }

    @PostMapping("/ingest/eonet")
    public ResponseEntity<Map<String, Object>> ingestEonet() {
        return ingest("EONET", dataIngestionService.ingestEonetEvents());
    }

    @PostMapping("/ingest/gdacs")
    public ResponseEntity<Map<String, Object>> ingestGdacs() {
        return ingest("GDACS", dataIngestionService.ingestGdacsEvents());
    }

    private ResponseEntity<Map<String, Object>> ingest(String source, int count) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "eventsIngested", count,
                "source", source
        ));
    }
}
