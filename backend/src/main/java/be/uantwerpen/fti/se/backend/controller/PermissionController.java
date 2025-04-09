package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/permissions")
public class PermissionController {
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private GroupRepository groupRepository;


    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public void createPermissions( @RequestBody PermissionEditDTO permission) {
        Permission newPermission = permissionService.NewPermission(permission);
        Group admin = groupRepository.findByName("Admins").get();
        admin.getPermissions().add(newPermission);
        groupRepository.save(admin);
        permissionRepository.save(newPermission);
    }

    @GetMapping("")
    @PreAuthorize("hasAuthority('see_permissions')")
    public List<Permission> getAllPermissions() {
        return ((List<Permission>) permissionRepository.findAll())
                .stream()
                .toList();
    }

    @GetMapping("/get/{id}")
    @PreAuthorize("hasAuthority('see_permissions')")
    public Permission getPermissions(@PathVariable Long id) {
        var permission = permissionRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission does not exist"));
        return permission;
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public void updatePermissions(@PathVariable long id, @RequestBody PermissionEditDTO permission) {
        var oldPermission = permissionRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission does not exist"));
        oldPermission = permissionService.EditPermission(permission, oldPermission);
        permissionRepository.save(oldPermission);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public void deletePermission(@PathVariable Long id) {
        if(permissionRepository.findById(id).isPresent()) {
            groupRepository.findAll().forEach(group -> {
               group.getPermissions().remove(permissionRepository.findById(id).get());
            });
            permissionRepository.deleteById(id);
        } else{
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission does not exist");
        }
    }
}
