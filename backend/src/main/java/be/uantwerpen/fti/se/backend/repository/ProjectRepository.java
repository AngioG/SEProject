package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import be.uantwerpen.fti.se.backend.model.projects.Status;

import java.util.List;

public interface ProjectRepository extends CrudRepository<Project, Long> {
    boolean existsByName(String name);

    @Query("SELECT p FROM Project p JOIN p.contributors c WHERE c.id = :userId")
    List<Project> findByContributorId(@Param("userId") long userId);

}
