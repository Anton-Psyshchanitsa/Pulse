package com.pulse.backend.dto;

import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDTO {

    private Long id;
    private String sourceEventId;
    private EventType type;
    private String title;
    private String description;
    private Double latitude;
    private Double longitude;
    private String country;
    private String region;
    private Instant timestamp;
    private Severity severity;
    private String source;
    private String sourceUrl;
}
