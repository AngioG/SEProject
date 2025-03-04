package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class DatabaseLoader {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public ProjectRepository projectRepository;

    public DatabaseLoader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    private void initDatabase() {
        //Initialize the database with users
        User u1 = new User("john.doe@uantwerpen.be", passwordEncoder.encode("password"), "Jhon", "Doe");
        userRepository.save(u1);
        User u2 = new User("dieter.balemans@uantwerpen.be", passwordEncoder.encode("password"), "Dieter", "Balemans");
        userRepository.save(u2);

        Project p1 = new Project("First Project", "description", Status.Draft);
        projectRepository.save(p1);
    }
}
