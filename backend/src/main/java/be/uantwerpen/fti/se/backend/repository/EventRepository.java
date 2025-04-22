package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.events.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;


@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    // You can add custom query methods here if needed
    List<Event> findByDateBetween(LocalDateTime start, LocalDateTime end);
}

