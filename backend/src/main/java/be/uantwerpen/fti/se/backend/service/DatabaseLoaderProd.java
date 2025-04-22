package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Profile("PROD")
public class DatabaseLoaderProd {
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired public UserRepository userRepository;
    @Autowired private PermissionRepository permissionRepository;
    @Autowired private GroupRepository groupRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private BatchRepository batchRepository;
    @Autowired private TagRepository tagRepository;
    @Autowired private ProjectService projectService;
    @Autowired private ImageService imageService;

    public DatabaseLoaderProd(UserRepository userRepository, ProductRepository productRepository, BatchRepository batchRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
    }

    @PostConstruct
    private void initDatabase() throws IOException {

        if(permissionRepository.count() == 0) {
            List<Permission> defaultPermissions = Arrays.asList(
                    new Permission("see_permissions", ""),
                    new Permission("manage_permissions", ""),
                    new Permission("manage_products", ""),
                    new Permission("manage_batches", ""),
                    new Permission("see_users", ""),
                    new Permission("see_users_project", ""),
                    new Permission("manage_users", ""),
                    new Permission("manage_wallet", ""),
                    new Permission("see_groups", ""),
                    new Permission("manage_groups", ""),
                    new Permission("manage_projects", ""),
                    new Permission("manage_events", ""),
                    new Permission("add_money_paypal", "")
            );
            permissionRepository.saveAll(defaultPermissions);
        }

        if(groupRepository.count() == 0) {
            Group gr1 = new Group("Admins");
            gr1.setPermissions((List<Permission>) permissionRepository.findAll());
            groupRepository.save(gr1);
            Group gr2 = new Group("Users");
            gr2.setPermissions((List<Permission>) permissionRepository.findByName("add_money_paypal").get());
            groupRepository.save(gr2);
        }

        if(userRepository.count() == 0) {
            User u1 = new User("john.doe@uantwerpen.be", passwordEncoder.encode("password"), "John", "Doe");
            userRepository.save(u1);

            User admin = new User("admin@uantwerpen.be", passwordEncoder.encode("admin"), "Admin", "Admin");
            admin.setGroups(StreamSupport.stream(groupRepository.findAll().spliterator(), false).collect(Collectors.toSet()));
            userRepository.save(admin);

            File eventImage = new File("src/main/java/be/uantwerpen/fti/se/backend/uploads/Event_test_picture.jpg");
            byte[] eventImageByte = Files.readAllBytes(eventImage.toPath());
            ImageData eventImageData = imageService.uploadImage(eventImage.getName(), "image/jpg", eventImageByte);
            Set<User> participants = new HashSet<>();
            participants.add(u1);
            participants.add(admin);
            Event test_event = new Event("test_event", "this is a test event", LocalDateTime.of(2025, 3, 16, 10, 30), 60, "Antwerp", null, participants);
            Event e = eventRepository.save(test_event);
            e.setCoverPicture(eventImageData);
            eventRepository.save(e);

            File projectImage = new File("src/main/java/be/uantwerpen/fti/se/backend/uploads/Project_Counterfeit.jpg");
            byte[] projectImageByte = Files.readAllBytes(projectImage.toPath());
            Set<User> contributors = new HashSet<>(Arrays.asList(u1, admin));
            Project testProject = new Project("Counterfeit Identification", "Automatic Identification of Counterfeit Electronic Components using optical inspection and measurements of electrical parameters", Status.Active, contributors);
            projectService.createProject(testProject, projectImage.getName(), "image/jpg", projectImageByte);

            projectImage = new File("src/main/java/be/uantwerpen/fti/se/backend/uploads/Project_Solar.jpg");
            projectImageByte = Files.readAllBytes(projectImage.toPath());
            contributors = new HashSet<>(List.of(u1));
            Project draftProject = new Project("Smart Solar Inverter",
                    "Designing a smart inverter system for solar energy applications with real-time monitoring and fault detection.",
                    Status.Draft, contributors);
            projectService.createProject(draftProject, projectImage.getName(), "image/jpg", projectImageByte);

            contributors = new HashSet<>(List.of(admin));
            Project completedProject = new Project("Wireless Power Transfer for Medical Devices",
                    "Researching and developing wireless power transfer systems for implantable medical devices to improve patient care.",
                    Status.On_hold, contributors);
            projectService.createProject(completedProject, null);
        }

        if(productRepository.count() == 0) {
            Product p1 = new Product("Laptop", "Powerful gaming laptop");
            Product p2 = new Product("Smartphone", "Latest model with AMOLED display");
            Product p3 = new Product("Wireless Headphones", "Noise cancelling over-ear headphones");

            Batch b1 = new Batch(p1, 50, 1200.00, LocalDateTime.now().minusDays(10));
            Batch b2 = new Batch(p2, 100, 850.00, LocalDateTime.now().minusDays(5));
            Batch b3 = new Batch(p3, 75, 180.00, LocalDateTime.now().minusDays(2));

            p1.setBatches(List.of(b1));
            p2.setBatches(List.of(b2));
            p3.setBatches(List.of(b3));

            productRepository.save(p1);
            productRepository.save(p2);
            productRepository.save(p3);

            Tag t1 = new Tag("Electronics");
            Tag t2 = new Tag("Wearable");
            Tag t3 = new Tag("Computing");
            tagRepository.save(t1);
            tagRepository.save(t2);
            tagRepository.save(t3);

            p1.setTags(Set.of(t1, t3));
            p2.setTags(Set.of(t1, t2));
            p3.setTags(Set.of(t2));
            productRepository.saveAll(List.of(p1, p2, p3));
        }
    }
}