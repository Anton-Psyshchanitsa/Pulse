package com.pulse.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.Instant;

@Entity
@Table(
        name = "events",
        indexes = {
                @Index(name = "idx_event_type", columnList = "type"),
                @Index(name = "idx_event_timestamp", columnList = "timestamp"),
                @Index(name = "idx_event_severity", columnList = "severity")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_events_source_event", columnNames = {"source", "source_event_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_event_id", nullable = false, length = 200)
    private String sourceEventId;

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
