package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.groups.Group;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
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
    public void createGroup(@RequestBody NewGroupDto group) {
        logger.info("POST: /groups/new");
        Group newGroup = groupService.createNewGroup(group);
        groupRepository.save(newGroup);
    }

    @PostMapping("/permission/{groupId}/{permissionId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_permissions')")
    public void addPermissionById(@PathVariable Long groupId, @PathVariable Long permissionId) {
        logger.info("POST: /groups/permission/{}/{}", groupId, permissionId);
        groupService.addPermissionById(groupId, permissionId);
    }

    @DeleteMapping("/permission/{groupId}/{permissionId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_permissions')")
    public void removePermissionById(@PathVariable Long groupId, @PathVariable Long permissionId) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(group.getName().equals("Admins") || group.getName().equals("Users")) {
            logger.info("Can't delete this group");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        logger.info("DELETE: /groups/permission/{}/{}", groupId, permissionId);
        groupService.removePermissionById(groupId, permissionId);
    }

    @PostMapping("/user/{groupId}/{userId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_users')")
    public void addUserById(@PathVariable Long groupId, @PathVariable Long userId) {
        logger.info("POST: /groups/user/{}/{}", groupId, userId);
        groupService.addUserById(groupId, userId);
    }

    @DeleteMapping("/user/{groupId}/{userId}")
    @PreAuthorize("hasAuthority('manage_groups') and hasAuthority('manage_users')")
    public void removeUserById(@PathVariable Long groupId, @PathVariable Long userId) {
        logger.info("DELETE: /groups/user/{}/{}", groupId, userId);
        groupService.removeUserById(groupId, userId);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('see_groups')")
    public Iterable<Group> getGroups() {
        logger.info("GET: /groups");
        return groupRepository.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_groups')")
    public Group getGroupById(@PathVariable Long id) {
        logger.info("GET: /groups/{}", id);
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return group;
    }
    @GetMapping("/users/{id}")
    @PreAuthorize("hasAuthority('see_groups')")
    public Iterable<UserGetDto> getUsersById(@PathVariable Long id) {
        logger.info("GET: /groups/users/{}", id);
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return ((List<User>)group.getUsers())
                .stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_groups')")
    public void deleteGroupById(@PathVariable Long id) {
        logger.info("DELETE: /groups/{}", id);
        groupService.deleteGroupById(id);
    }
}
