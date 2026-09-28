package com.pulse.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasksService {

    private final DataIngestionService dataIngestionService;

    @Scheduled(fixedRate = 600000)
    public void fetchUsgsEarthquakes() {
        log.info("Starting scheduled USGS earthquakes ingestion");
        int count = dataIngestionService.ingestUsgsData();
        log.info("Completed USGS earthquakes ingestion: {} events", count);
    }

    @Scheduled(fixedRate = 3600000)
    public void fetchNasaFires() {
        log.info("Starting scheduled NASA FIRMS fires ingestion");
        int count = dataIngestionService.ingestNasaFires();
        log.info("Completed NASA FIRMS fires ingestion: {} events", count);
    }
}