package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

    private final ModelMapper modelmapper = new ModelMapper();

    Logger logger = LoggerFactory.getLogger(GroupController.class);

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
}
