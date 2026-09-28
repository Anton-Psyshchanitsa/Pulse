package com.pulse.backend.repository;

import com.pulse.backend.model.Event;
import com.pulse.backend.model.EventType;
import com.pulse.backend.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByTimestampAfterOrderByTimestampDesc(Instant since);

    List<Event> findByTypeOrderByTimestampDesc(EventType type);

    List<Event> findBySeverityOrderByTimestampDesc(Severity severity);

    @Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.timestamp DESC")
    List<Event> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT e FROM Event e WHERE e.type IN :types AND e.timestamp > :since ORDER BY e.timestamp DESC")
    List<Event> findByTypesAndTimestampAfter(@Param("types") List<EventType> types, @Param("since") Instant since);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.timestamp > :since")
    Long countEventsSince(@Param("since") Instant since);
}