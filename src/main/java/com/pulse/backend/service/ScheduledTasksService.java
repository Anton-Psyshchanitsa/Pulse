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

    @Scheduled(initialDelay = 900000, fixedRate = 900000)
    public void refreshCrisisFeeds() {
        log.info("Scheduled ingest: USGS + EONET + GDACS");
        dataIngestionService.ingestUsgsData();
        dataIngestionService.ingestEonetEvents();
        dataIngestionService.ingestGdacsEvents();
    }

    @Scheduled(initialDelay = 10800000, fixedRate = 10800000)
    public void refreshNasaFires() {
        log.info("Scheduled ingest: NASA FIRMS");
        dataIngestionService.ingestNasaFires();
    }
}
