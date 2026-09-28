package com.pulse.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.Instant;

@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_event_type", columnList = "type"),
        @Index(name = "idx_event_timestamp", columnList = "timestamp"),
        @Index(name = "idx_event_severity", columnList = "severity")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EventType type;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "geography(Point, 4326)")
    private Point location;

    @Column(length = 100)
    private String country;

    @Column(length = 100)
    private String region;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Column(nullable = false, length = 50)
    private String source;

    @Column(length = 1000)
    private String sourceUrl;

    @CreationTimestamp
    private Instant createdAt;
}