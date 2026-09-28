package com.pulse.backend.service;

import com.pulse.backend.dto.EventDTO;
import com.pulse.backend.model.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventDTO toDTO(Event event) {
        if (event == null) {
            return null;
        }

        return EventDTO.builder()
                .id(event.getId())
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
        event.setType(dto.getType());
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setCountry(dto.getCountry());
        event.setRegion(dto.getRegion());
        event.setTimestamp(dto.getTimestamp());
        event.setSeverity(dto.getSeverity());
        event.setSource(dto.getSource());
        event.setSourceUrl(dto.getSourceUrl());

        return event;
    }
}