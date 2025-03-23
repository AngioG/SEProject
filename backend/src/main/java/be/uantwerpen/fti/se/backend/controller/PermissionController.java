package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    // Endpoint to create a new permission
    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public ResponseEntity<?> createPermissions(@RequestBody PermissionEditDTO permission) {
        try {
            Permission newPermission = permissionService.NewPermission(permission);
            permissionRepository.save(newPermission);
            return ResponseEntity.status(HttpStatus.CREATED).body(newPermission);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to create permission: " + e.getMessage());
        }
    }

    // Endpoint to fetch all permissions
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('see_permissions')")
    public ResponseEntity<List<Permission>> getAllPermissions() {
        try {
            List<Permission> permissions = (List<Permission>) permissionRepository.findAll();
            return ResponseEntity.ok(permissions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Endpoint to fetch permission by ID
    @GetMapping("/get/{id}")
    @PreAuthorize("hasAuthority('see_permissions')")
    public ResponseEntity<?> getPermissions(@PathVariable Long id) {
        try {
            Permission permission = permissionRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission does not exist"));
            return ResponseEntity.ok(permission);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Endpoint to update a permission
    @PostMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public ResponseEntity<?> updatePermissions(@PathVariable long id, @RequestBody PermissionEditDTO permission) {
        try {
            Permission oldPermission = permissionRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Permission does not exist"));
            oldPermission = permissionService.EditPermission(permission, oldPermission);
            permissionRepository.save(oldPermission);
            return ResponseEntity.ok(oldPermission);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to update permission: " + e.getMessage());
        }
    }

    // Endpoint to delete a permission
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public ResponseEntity<?> deletePermission(@PathVariable Long id) {
        try {
            if (permissionRepository.findById(id).isPresent()) {
                groupRepository.findAll().forEach(group -> {
                    group.getPermissions().remove(permissionRepository.findById(id).get());
                });
                permissionRepository.deleteById(id);
                return ResponseEntity.ok("Permission deleted successfully");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Permission does not exist");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete permission: " + e.getMessage());
        }
    }
}
