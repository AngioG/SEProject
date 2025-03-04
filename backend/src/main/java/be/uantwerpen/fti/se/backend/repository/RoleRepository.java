package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.Role;
import org.springframework.data.repository.CrudRepository;

public interface RoleRepository extends CrudRepository<Role, Long> {
}
