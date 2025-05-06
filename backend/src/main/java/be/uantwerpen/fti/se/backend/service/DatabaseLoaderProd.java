package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.website.Website;
import be.uantwerpen.fti.se.backend.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    @Autowired private WebsiteRepository websiteRepository;
    @Autowired private ImageService imageService;

    public DatabaseLoaderProd(UserRepository userRepository, ProductRepository productRepository, BatchRepository batchRepository, WebsiteRepository websiteRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
        this.websiteRepository = websiteRepository;
    }

    @PostConstruct
    private void initDatabase() throws IOException {

        if(permissionRepository.count() == 0) {
            List<Permission> defaultPermissions = Arrays.asList(
                    new Permission("see_permissions", ""),
                    new Permission("manage_permissions", ""),
                    new Permission("see_products", ""),
                    new Permission("buy_products", ""),
                    new Permission("manage_products", ""),
                    new Permission("manage_batches", ""),
                    new Permission("see_users", ""),
                    new Permission("see_users_project", ""),
                    new Permission("manage_users", ""),
                    new Permission("manage_wallet", ""),
                    new Permission("see_groups", ""),
                    new Permission("manage_groups", ""),
                    new Permission("see_projects", ""),
                    new Permission("join_projects", ""),
                    new Permission("manage_projects", ""),
                    new Permission("see_events", ""),
                    new Permission("join_events", ""),
                    new Permission("manage_events", ""),
                    new Permission("email_verified", ""),
                    new Permission("manage_shopping_list", ""),
                    new Permission("add_money_paypal", ""),
                    new Permission("see_conversion_rate", ""),
                    new Permission("edit_conversion_rate", ""),
                    new Permission("manage_access_portal", "")
            );
            permissionRepository.saveAll(defaultPermissions);
        }

        if(groupRepository.count() == 0) {
            Group gr1 = new Group("Admins");
            gr1.setPermissions((List<Permission>) permissionRepository.findAll());
            groupRepository.save(gr1);
            Group gr2 = new Group("Users");
            List<Permission> usersPermissions = Arrays.asList(
                    permissionRepository.findByName("buy_products").get(),
                    permissionRepository.findByName("see_products").get(),
                    permissionRepository.findByName("see_projects").get(),
                    permissionRepository.findByName("join_projects").get(),
                    permissionRepository.findByName("see_events").get(),
                    permissionRepository.findByName("join_events").get(),
                    permissionRepository.findByName("email_verified").get(),
                    permissionRepository.findByName("add_money_paypal").get(),
                    permissionRepository.findByName("see_conversion_rate").get()
            );
            gr2.setPermissions(usersPermissions);
            groupRepository.save(gr2);
            Group gr3 = new Group("Pending");
            List<Permission> pendingPermissions = Arrays.asList(
                    permissionRepository.findByName("email_verified").get(),
                    permissionRepository.findByName("see_products").get(),
                    permissionRepository.findByName("see_projects").get(),
                    permissionRepository.findByName("see_events").get()
            );
            gr3.setPermissions(pendingPermissions);
            groupRepository.save(gr3);
        }

        if(userRepository.count() == 0) {
            User u1 = new User("john.doe@uantwerpen.be", passwordEncoder.encode("password"), "John", "Doe");
            u1.addGroup(groupRepository.findByName("Users").get());
            userRepository.save(u1);

            User admin = new User("admin@uantwerpen.be", passwordEncoder.encode("admin"), "Admin", "Admin");
            admin.addGroup(groupRepository.findByName("Admins").get());
            admin.addGroup(groupRepository.findByName("Users").get());
            admin.setImagineCoinBalance(2000);
            userRepository.save(admin);

            User pending = new User("pending@gmail.com", passwordEncoder.encode("password"), "Pending", "User");
            pending.addGroup(groupRepository.findByName("Pending").get());
            userRepository.save(pending);

            ClassPathResource eventImage = new ClassPathResource("images/Event_test_picture.jpg");
            byte[] eventImageByte = StreamUtils.copyToByteArray(eventImage.getInputStream());
            ImageData eventImageData = imageService.uploadImage(eventImage.getFilename(), "image/jpg", eventImageByte);
            Set<User> participants = new HashSet<>();
            participants.add(u1);
            participants.add(admin);
            Event test_event = new Event("test_event", "this is a test event", LocalDateTime.of(2025, 3, 16, 10, 30), LocalDateTime.of(2025, 3, 16, 12, 30), "Antwerp", null, participants);
            Event e = eventRepository.save(test_event);
            e.setCoverPicture(eventImageData);
            e.setStatus(EventStatus.planned);
            e.setOrganizer("iMagineLab");
            eventRepository.save(e);

            ClassPathResource projectImage = new ClassPathResource("images/Project_Counterfeit.jpg");
            byte[] projectImageByte = StreamUtils.copyToByteArray(projectImage.getInputStream());
            Set<User> contributors = new HashSet<>(Arrays.asList(u1, admin));
            Project testProject = new Project("Counterfeit Identification", "Automatic Identification of Counterfeit Electronic Components using optical inspection and measurements of electrical parameters", Status.Active, contributors);
            projectService.createProject(testProject, projectImage.getFilename(), "image/jpg", projectImageByte);

            projectImage = new ClassPathResource("images/Project_Solar.jpg");
            projectImageByte = StreamUtils.copyToByteArray(projectImage.getInputStream());
            contributors = new HashSet<>(List.of(u1));
            Project draftProject = new Project("Smart Solar Inverter",
                    "Designing a smart inverter system for solar energy applications with real-time monitoring and fault detection.",
                    Status.Draft, contributors);
            projectService.createProject(draftProject, projectImage.getFilename(), "image/jpg", projectImageByte);

            contributors = new HashSet<>(List.of(admin));
            Project completedProject = new Project("Wireless Power Transfer for Medical Devices",
                    "Researching and developing wireless power transfer systems for implantable medical devices to improve patient care.",
                    Status.On_hold, contributors);
            projectService.createProject(completedProject, null);

            contributors = new HashSet<>(List.of(u1));
            Project canceledProject = new Project("Smart Home Automation with IoT",
                    "Designing a smart home system using IoT sensors for energy efficiency, security, and automation.",
                    Status.Canceled, contributors);
            projectService.createProject(canceledProject, null);

            projectImage = new ClassPathResource("images/Project_Battery.jpg");
            projectImageByte = StreamUtils.copyToByteArray(projectImage.getInputStream());
            contributors = new HashSet<>(List.of(u1, admin));
            Project johnAdminProject = new Project("Next-Generation Battery Technology",
                    "Developing high-performance, long-lasting battery technology for electric vehicles and renewable energy storage.",
                    Status.Completed, contributors);
            projectService.createProject(johnAdminProject, projectImage.getFilename(), "image/jpg", projectImageByte);

            ClassPathResource imagineLabLogo = new ClassPathResource("images/imaginelab_logo.png");
            byte[] imagineLabBytes = StreamUtils.copyToByteArray(imagineLabLogo.getInputStream());
            imageService.uploadImage(imagineLabLogo.getFilename(), "image/png", imagineLabBytes);

            ClassPathResource imagineLabBackground = new ClassPathResource("images/background.jpg");
            byte[] imagineLabBackgroundBytes = StreamUtils.copyToByteArray(imagineLabBackground.getInputStream());
            imageService.uploadImage(imagineLabBackground.getFilename(), "image/jpg", imagineLabBackgroundBytes);
        }

        if(productRepository.count() == 0) {
            ClassPathResource productImage = new ClassPathResource("images/Product_Laptop.jpg");
            byte[] productImageByte = StreamUtils.copyToByteArray(productImage.getInputStream());
            ImageData image = imageService.uploadImage(productImage.getFilename(), "image/jpg", productImageByte);
            Product p1 = new Product("Laptop", "Powerful gaming laptop");
            p1 = productRepository.save(p1);
            p1.setImage(image);
            p1 = productRepository.save(p1);

            productImage = new ClassPathResource("images/Product_Smartphone.jpg");
            productImageByte = StreamUtils.copyToByteArray(productImage.getInputStream());
            image = imageService.uploadImage(productImage.getFilename(), "image/jpg", productImageByte);
            Product p2 = new Product("Smartphone", "Latest model with AMOLED display");
            p2 = productRepository.save(p2);
            p2.setImage(image);
            p2 = productRepository.save(p2);

            productImage = new ClassPathResource("images/Product_WirelessHeadphones.jpg");
            productImageByte = StreamUtils.copyToByteArray(productImage.getInputStream());
            image = imageService.uploadImage(productImage.getFilename(), "image/jpg", productImageByte);
            Product p3 = new Product("Wireless Headphones", "Noise cancelling over-ear headphones");
            p3 = productRepository.save(p3);
            p3.setImage(image);
            p3 = productRepository.save(p3);

            Batch b1 = new Batch(p1, 50, 1200.00, LocalDateTime.now().minusDays(10), java.time.LocalDate.now().plusMonths(6));
            Batch b2 = new Batch(p2, 100, 850.00, LocalDateTime.now().minusDays(5), java.time.LocalDate.now().plusMonths(3));
            Batch b3 = new Batch(p3, 75, 180.00, LocalDateTime.now().minusDays(2), java.time.LocalDate.now().plusMonths(1));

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

        if(websiteRepository.count() == 0)
        {
            Website w1 = new Website();
            w1.setLink("https://www.facebook.com/imaginelab.be");
            w1.setName("Facebook");
            w1.setDescription("Connect to us via Facebook");

            Website w2 = new Website();
            w2.setName("LinkedIn");
            w2.setLink("https://www.linkedin.com/company/imaginelab-be/posts/?feedView=all");
            w2.setDescription("Network with us on LinkedIn");

            websiteRepository.save(w1);
            websiteRepository.save(w2);
        }
    }
}