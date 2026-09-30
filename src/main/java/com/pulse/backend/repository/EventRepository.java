package com.pulse.backend.repository;

import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    Optional<Event> findBySourceAndSourceEventId(String source, String sourceEventId);

    List<Event> findBySourceAndSourceEventIdIn(String source, Collection<String> sourceEventIds);

    List<Event> findByTimestampAfterOrderByTimestampDesc(Instant since);

    List<Event> findByTypeOrderByTimestampDesc(EventType type);

    List<Event> findBySeverityOrderByTimestampDesc(Severity severity);

    @Query(value = """
            SELECT * FROM events e
            WHERE e.timestamp >= :since
              AND ST_Intersects(
                          CAST(e.location AS geometry),
                          ST_MakeEnvelope(:minLon, :minLat, :maxLon, :maxLat, 4326)
                  )
            ORDER BY e.timestamp DESC
            """, nativeQuery = true)
    List<Event> findInBoundingBox(
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            @Param("since") Instant since
    );
}
