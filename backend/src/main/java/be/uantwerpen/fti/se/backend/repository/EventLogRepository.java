package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.report.EventLog;
import be.uantwerpen.fti.se.backend.model.report.ProjectLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EventLogRepository extends JpaRepository<EventLog, Long> {
    Optional<EventLog> findTopByEventIdOrderBySnapshotTimeDesc(Long eventId);

    @Query("SELECT COUNT(c) FROM Event e JOIN e.participants c WHERE e.id = :eventId")
    int countParticipantsByEventId(@Param("eventId") Long eventId);
}
