package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.Group;
import be.uantwerpen.fti.se.backend.model.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DatabaseLoader {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserRepository userRepository;
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private GroupRepository groupRepository;

    public DatabaseLoader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    private void initPermissions() {
        List<Permission> defaultPermissions = Arrays.asList(
                new Permission("see_permissions", ""),
                new Permission("see_permissions", ""),

                new Permission("manage_products", ""),
                new Permission("add_batches", ""),

                new Permission("see_users", ""),
                new Permission("manage_users", ""),
                new Permission("manage_wallet", ""),

                new Permission("see_groups", ""),
                new Permission("mangae_groups", ""),

                new Permission("manage_projects", ""),
                new Permission("manage_events", "")
        );
        permissionRepository.saveAll(defaultPermissions);
    }

    @PostConstruct
    private void initGroups(){
        Group gr1 = new Group("Admins");
        gr1.setPermissions(((List<Permission>) permissionRepository.findAll())
                .stream()
                .toList());
        groupRepository.save(gr1);
    }

    @PostConstruct
    private void initUsers() {
        //Initialize the database with users
        User u1 = new User("john.doe@uantwerpen.be", passwordEncoder.encode("password"), "Jhon", "Doe");
        userRepository.save(u1);
        User u2 = new User("dieter.balemans@uantwerpen.be", passwordEncoder.encode("password"), "Dieter", "Balemans");
        userRepository.save(u2);
        User admin = new User("admin", passwordEncoder.encode("admin"), "Admin", "Admin");
        userRepository.save(admin);
    }




}
