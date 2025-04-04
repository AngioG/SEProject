package be.uantwerpen.fti.se.backend.service;


import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.groups.dto.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class GroupService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    PermissionRepository permissionRepository;

    private final ModelMapper modelmapper = new ModelMapper();

    public Group createNewGroup(NewGroupDto dtoGroup) {
        Group newGroup = new Group();
        newGroup.setName(dtoGroup.getName());
        return newGroup;
    }

    public void addPermissionById(Long groupId, Long permissionId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));
        group.addPermission(permission);
        groupRepository.save(group);
    }

    public void removePermissionById(Long groupId, Long permissionId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));
        if(group.getName().equals("Admins"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        group.removePermission(permission);
        groupRepository.save(group);
    }

    public void addUserById(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.addGroup(group);
        group.addUser(user);
        userRepository.save(user);
        groupRepository.save(group);
    }

    public void removeUserById(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if(group.getName().equals("Users"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(user.getFirstName().equals("Admin"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        user.removeGroup(group);
        group.removeUser(user);
        userRepository.save(user);
        groupRepository.save(group);
    }
    public void deleteGroupById(Long id) {
        // Remove group from the users
        Group group = groupRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(group.getName().equals("Users") || group.getName().equals("Admins"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        List<User> users = (List<User>)userRepository.findAll();
        for (User user : users) {
            Set<Group> groups = user.getGroups();
            groups.removeIf(item -> item.getId() == id);
            user.setGroups(groups);
            userRepository.save(user);
        }

        // Remove group from the groups repository
        groupRepository.deleteById(id);
    }
}
