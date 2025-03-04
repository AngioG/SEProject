package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.events.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface EventRepository extends CrudRepository<Event, Long> {
    // You can add custom query methods here if needed
}

