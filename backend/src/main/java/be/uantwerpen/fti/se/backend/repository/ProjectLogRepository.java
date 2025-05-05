package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.report.ProjectLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectLogRepository extends JpaRepository<ProjectLog, Long> {
    Optional<ProjectLog> findTopByProjectIdOrderBySnapshotTimeDesc(Long projectId);

    @Query("SELECT COUNT(c) FROM Project p JOIN p.contributors c WHERE p.id = :projectId")
    int countContributorsByProjectId(@Param("projectId") Long projectId);

}
