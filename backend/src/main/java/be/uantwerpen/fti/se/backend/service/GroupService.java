package be.uantwerpen.fti.se.backend.service;


import be.uantwerpen.fti.se.backend.model.DTOs.groups.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.User;
import be.uantwerpen.fti.se.backend.model.Group;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class GroupService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupRepository groupRepository;

    private final ModelMapper modelmapper = new ModelMapper();

    public Group createNewGroup(NewGroupDto dtoGroup) {
        Group newGroup = new Group();
        newGroup.setName(dtoGroup.getName());
        return newGroup;
    }
    public void deleteGroupById(Long id) {
        // Remove group from the users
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
