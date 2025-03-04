package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import org.springframework.data.repository.CrudRepository;

public interface ProjectRepository extends CrudRepository<Project, Long> {
    boolean existsByName(String name);
}
