package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.Permission;
import org.springframework.data.repository.CrudRepository;

public interface PermissionRepository extends CrudRepository<Permission, Long>
{}
