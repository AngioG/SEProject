package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface PermissionRepository extends CrudRepository<Permission, Long>
{
    Optional<Permission> findByName(String name);
}
