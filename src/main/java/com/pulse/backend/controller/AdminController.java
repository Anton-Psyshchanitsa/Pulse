package com.pulse.backend.controller;

import com.pulse.backend.service.DataIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final DataIngestionService dataIngestionService;

    @PostMapping("/ingest/usgs")
    public ResponseEntity<Map<String, Object>> ingestUsgs() {
        int count = dataIngestionService.ingestUsgsData();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "eventsIngested", count,
                "source", "USGS"
        ));
    }

    @PostMapping("/ingest/nasa")
    public ResponseEntity<Map<String, Object>> ingestNasa() {
        int count = dataIngestionService.ingestNasaFires();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "eventsIngested", count,
                "source", "NASA_FIRMS"
        ));
    }
}