package com.pulse.backend.service;

import com.pulse.backend.dto.EventDTO;
import com.pulse.backend.geo.GeoFactory;
import com.pulse.backend.model.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventMapper {

    private final GeoFactory geoFactory;

    public EventDTO toDTO(Event event) {
        if (event == null) {
            return null;
        }

        return EventDTO.builder()
                .id(event.getId())
                .sourceEventId(event.getSourceEventId())
                .type(event.getType())
                .title(event.getTitle())
                .description(event.getDescription())
                .latitude(event.getLocation() != null ? event.getLocation().getY() : null)
                .longitude(event.getLocation() != null ? event.getLocation().getX() : null)
                .country(event.getCountry())
                .region(event.getRegion())
                .timestamp(event.getTimestamp())
                .severity(event.getSeverity())
                .source(event.getSource())
                .sourceUrl(event.getSourceUrl())
                .build();
    }

    public Event toEntity(EventDTO dto) {
        if (dto == null) {
            return null;
        }

        Event event = new Event();
        event.setId(dto.getId());
        event.setSourceEventId(dto.getSourceEventId() != null ? dto.getSourceEventId() : "manual-" + System.nanoTime());
        event.setType(dto.getType());
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setCountry(dto.getCountry());
        event.setRegion(dto.getRegion());
        event.setTimestamp(dto.getTimestamp());
        event.setSeverity(dto.getSeverity());
        event.setSource(dto.getSource() != null ? dto.getSource() : "MANUAL");
        event.setSourceUrl(dto.getSourceUrl());

        if (dto.getLongitude() != null && dto.getLatitude() != null) {
            event.setLocation(geoFactory.point(dto.getLongitude(), dto.getLatitude()));
        }

        return event;
    }

    public void copyUpdatableFields(Event target, Event source) {
        target.setType(source.getType());
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setLocation(source.getLocation());
        target.setCountry(source.getCountry());
        target.setRegion(source.getRegion());
        target.setTimestamp(source.getTimestamp());
        target.setSeverity(source.getSeverity());
        target.setSourceUrl(source.getSourceUrl());
    }
}
