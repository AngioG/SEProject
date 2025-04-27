package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.events.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;


@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    // You can add custom query methods here if needed
    @Query("SELECT e FROM Event e WHERE e.startTime <= :end AND e.endTime >= :start")
    List<Event> findEventsOverlapping(LocalDateTime start, LocalDateTime end);

}

