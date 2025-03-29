package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.groups.dto.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.GroupService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupService groupService;

    private final ModelMapper modelmapper = new ModelMapper();

    Logger logger = LoggerFactory.getLogger(GroupController.class);

    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_groups')")
    public ResponseEntity<?> createGroup(@RequestBody NewGroupDto group) {
        logger.info("POST: /groups/new");
        try {
            Group newGroup = groupService.createNewGroup(group);
            groupRepository.save(newGroup);
            return ResponseEntity.status(HttpStatus.CREATED).body(newGroup);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to create group: " + e.getMessage());
        }
    }

    @PostMapping("/permission/{groupId}/{permissionId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_permissions')")
    public ResponseEntity<?> addPermissionById(@PathVariable Long groupId, @PathVariable Long permissionId) {
        logger.info("POST: /groups/permission/{}/{}", groupId, permissionId);
        try {
            groupService.addPermissionById(groupId, permissionId);
            return ResponseEntity.ok("Permission added successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to add permission: " + e.getMessage());
        }
    }

    @DeleteMapping("/permission/{groupId}/{permissionId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_permissions')")
    public ResponseEntity<?> removePermissionById(@PathVariable Long groupId, @PathVariable Long permissionId) {
        logger.info("DELETE: /groups/permission/{}/{}", groupId, permissionId);
        try {
            groupService.removePermissionById(groupId, permissionId);
            return ResponseEntity.ok("Permission removed successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to remove permission: " + e.getMessage());
        }
    }

    @PostMapping("/user/{groupId}/{userId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_users')")
    public ResponseEntity<?> addUserById(@PathVariable Long groupId, @PathVariable Long userId) {
        logger.info("POST: /groups/user/{}/{}", groupId, userId);
        try {
            groupService.addUserById(groupId, userId);
            return ResponseEntity.ok("User added successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to add user: " + e.getMessage());
        }
    }

    @DeleteMapping("/user/{groupId}/{userId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_users')")
    public ResponseEntity<?> removeUserById(@PathVariable Long groupId, @PathVariable Long userId) {
        logger.info("DELETE: /groups/user/{}/{}", groupId, userId);
        try {
            groupService.removeUserById(groupId, userId);
            return ResponseEntity.ok("User removed successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to remove user: " + e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasAuthority('see_groups')")
    public ResponseEntity<Iterable<Group>> getGroups() {
        logger.info("GET: /groups");
        try {
            Iterable<Group> groups = groupRepository.findAll();
            return ResponseEntity.ok(groups);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_groups')")
    public ResponseEntity<?> getGroupById(@PathVariable Long id) {
        logger.info("GET: /groups/{}", id);
        try {
            Group group = groupRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
            return ResponseEntity.ok(group);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Group not found with ID: " + id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to retrieve group: " + e.getMessage());
        }
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAuthority('see_groups')")
    public ResponseEntity<?> getUsersById(@PathVariable Long id) {
        logger.info("GET: /groups/users/{}", id);
        try {
            Group group = groupRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
            List<UserGetDto> userDtos = ((List<User>) group.getUsers())
                    .stream()
                    .map(user -> modelmapper.map(user, UserGetDto.class))
                    .toList();
            return ResponseEntity.ok(userDtos);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Group not found with ID: " + id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to retrieve users: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_groups')")
    public ResponseEntity<?> deleteGroupById(@PathVariable Long id) {
        logger.info("DELETE: /groups/{}", id);
        try {
            if(groupRepository.findById(id).get().getName().toLowerCase() != "admins"){
            groupService.deleteGroupById(id);
            return ResponseEntity.ok("Group deleted successfully.");}
            else{
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete the Admin group");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Failed to delete group with ID: " + id);
        }
    }

}
