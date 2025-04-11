package be.uantwerpen.fti.se.backend.service;


import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionService {
    @Autowired
    private PermissionRepository permissionRepository;

    public Permission NewPermission(PermissionEditDTO newPermission) {
        return EditPermission(newPermission, new Permission());
    }

    public Permission EditPermission(PermissionEditDTO newPermission, Permission oldPermission) {
        if(newPermission.getName() == null || newPermission.getName().trim().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't accept empty name");

        if (permissionRepository.findByName(newPermission.getName()).isPresent()
                && oldPermission.getName() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission already exists");

        if(oldPermission.getName() != null &&  ! oldPermission.getName().equals(newPermission.getName()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't edit a permission's name");

        oldPermission.setName(newPermission.getName());
        oldPermission.setDescription(newPermission.getDescription());
        return oldPermission;
    }

    public Set<Permission> GetUserPermissions(User user) {
        if(user == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found");
        return user.getGroups().stream()
                .flatMap(group -> group.getPermissions().stream()).collect(Collectors.toSet());
    }
}
