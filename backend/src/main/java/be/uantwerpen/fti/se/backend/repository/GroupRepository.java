package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface GroupRepository extends CrudRepository<Group, Long> {
    Optional<Group> findByName(String s);
}
