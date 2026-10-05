package com.pulse.backend.repository;

import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> timestampAfter(Instant since) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("timestamp"), since);
    }

    public static Specification<Event> typesIn(List<EventType> types) {
        if (types == null || types.isEmpty()) {
            return null;
        }
        return (root, query, cb) -> root.get("type").in(types);
    }

    public static Specification<Event> severityEquals(Severity severity) {
        if (severity == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("severity"), severity);
    }

    public static Specification<Event> keyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        String like = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), like),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), like),
                cb.like(cb.lower(cb.coalesce(root.get("country"), "")), like)
        );
    }
}
