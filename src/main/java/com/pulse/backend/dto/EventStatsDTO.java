package com.pulse.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventStatsDTO {

    private Long totalEvents;
    private Map<String, Long> eventsByType;
    private Map<String, Long> eventsBySeverity;
    private Map<String, Long> eventsByCountry;
}