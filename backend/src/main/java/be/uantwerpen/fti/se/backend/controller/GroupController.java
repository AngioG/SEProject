package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.DTOs.groups.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.User;
import be.uantwerpen.fti.se.backend.model.DTOs.users.UserGetDto;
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
import be.uantwerpen.fti.se.backend.model.Group;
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
/*
    @PostMapping("")
    @PreAuthorize("hasAuthority('manage_groups')")
    @PreAuthorize("hasAuthority('manage_permissions')")
    public void addPermission(@PathVariable Long groupId, @PathVariable Long permissionId)*/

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
    public Iterable<UserGetDto> getUserById(@PathVariable Long id) {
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
        groupService.deleteGroupById(id);
    }
}
