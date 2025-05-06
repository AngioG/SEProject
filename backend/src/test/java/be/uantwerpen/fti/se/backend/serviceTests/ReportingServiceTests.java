package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.model.report.BatchModificationLog;
import be.uantwerpen.fti.se.backend.model.report.EventLog;
import be.uantwerpen.fti.se.backend.model.report.ProjectLog;
import be.uantwerpen.fti.se.backend.repository.*;
import be.uantwerpen.fti.se.backend.service.ReportingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.events.Event;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportingServiceTest {

    @Mock
    private BatchRepository batchRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockLogRepository logRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectLogRepository projectLogRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventLogRepository eventLogRepository;

    @InjectMocks
    private ReportingService reportingService;

    private BatchModificationLog sampleLog;
    private Batch sampleBatch;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleLog = new BatchModificationLog();
        sampleLog.setProductId(1L);
        sampleLog.setProductName("Widget");
        sampleLog.setBatchId(10L);
        sampleLog.setModificationType("ADD");
        sampleLog.setTimestamp(LocalDateTime.of(2025, 5, 1, 10, 0));
        sampleLog.setQuantityChange(5);
        sampleLog.setNewQuantity(15);

        sampleBatch = new Batch();
        sampleBatch.setId(10L);
        sampleBatch.setPurchaseDate(LocalDateTime.of(2025, 4, 1,10,30));
        sampleBatch.setExpirationDate(LocalDate.of(2025, 12, 1));
        sampleBatch.setPurchasePrice(19.99);

        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("Widget");
        Tag tag = new Tag();
        tag.setName("Electronics");
        sampleProduct.setTags(Set.of(tag));
    }

    @Test
    void testGenerateFullProductBatchCsv_Success() {
        List<BatchModificationLog> logs = new ArrayList<>();
        logs.add(sampleLog); // Assume sampleLog is properly initialized
        when(logRepository.findAll()).thenReturn(logs);
        when(batchRepository.findById(10L)).thenReturn(Optional.of(sampleBatch));
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        String result = reportingService.generateFullProductBatchCsv();

        assertTrue(result.contains("Widget"));
        assertTrue(result.contains("Batch-10"));
        assertTrue(result.contains("Electronics"));
    }

    @Test
    void testGenerateFullProductBatchCsv_BatchNotFound() {
        List<BatchModificationLog> logs = new ArrayList<>();
        logs.add(sampleLog); // Assume sampleLog is properly initialized
        when(logRepository.findAll()).thenReturn(logs);
        when(batchRepository.findById(10L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reportingService.generateFullProductBatchCsv());

        assertTrue(ex.getMessage().contains("Batch not found"));
    }

    @Test
    void testGenerateFullProductBatchCsv_ProductNotFound() {
        List<BatchModificationLog> logs = new ArrayList<>();
        logs.add(sampleLog); // Assume sampleLog is properly initialized
        when(logRepository.findAll()).thenReturn(logs);
        when(batchRepository.findById(10L)).thenReturn(Optional.of(sampleBatch));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reportingService.generateFullProductBatchCsv());

        assertTrue(ex.getMessage().contains("Product not found"));
    }

    @Test
    void testGenerateProjectProgressCsv_Success() {
        ProjectLog log = new ProjectLog(1L, "Project Alpha", Status.Active, 3, LocalDateTime.now());
        List<ProjectLog> logs = new ArrayList<>();
        logs.add(log);

        when(projectLogRepository.findAll()).thenReturn(logs);

        String result = reportingService.generateProjectProgressCsv();

        assertTrue(result.contains("Project Alpha"));
        assertTrue(result.contains("Active")); // adjust based on actual `toString()` of Status
    }


    @Test
    void testGenerateEventProgressCsv_Success() {
        EventLog log = new EventLog(
                1L,
                "Hackathon",
                LocalDateTime.of(2025, 6, 1, 9, 0),
                LocalDateTime.of(2025, 6, 1, 17, 0),
                10,
                "Alice",
                EventStatus.passed, // use the correct enum value for "passed"
                LocalDateTime.now()
        );

        List<EventLog> logs = new ArrayList<>();
        logs.add(log);

        when(eventLogRepository.findAll()).thenReturn(logs);

        String result = reportingService.generateEventProgressCsv();

        assertTrue(result.contains("Hackathon"));
        assertTrue(result.contains("Alice"));
        assertTrue(result.contains("passed"));
    }

    @Test
    void testTakeDailyProjectSnapshots_CreatesNewLogIfNoPreviousExists() {
        Project project = new Project();
        project.setId(1L);
        project.setName("Alpha");
        project.setStatus(Status.Active);

        when(projectRepository.findAll()).thenReturn(List.of(project));
        when(projectLogRepository.countContributorsByProjectId(1L)).thenReturn(3);
        when(projectLogRepository.findTopByProjectIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.empty());

        reportingService.takeDailyProjectSnapshots();

        verify(projectLogRepository, times(1)).save(any(ProjectLog.class));
    }

    @Test
    void testTakeDailyProjectSnapshots_CreatesNewLogIfProjectChanged() {
        Project project = new Project();
        project.setId(1L);
        project.setName("Beta");
        project.setStatus(Status.Completed);

        ProjectLog previousLog = new ProjectLog();
        previousLog.setProjectId(1L);
        previousLog.setProjectName("Beta");
        previousLog.setStatus(Status.Active);
        previousLog.setContributorCount(4);
        previousLog.setSnapshotTime(LocalDateTime.now().minusDays(1));

        when(projectRepository.findAll()).thenReturn(List.of(project));
        when(projectLogRepository.countContributorsByProjectId(1L)).thenReturn(5);
        when(projectLogRepository.findTopByProjectIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.of(previousLog));

        reportingService.takeDailyProjectSnapshots();

        verify(projectLogRepository, times(1)).save(any(ProjectLog.class));
    }

    @Test
    void testTakeDailyProjectSnapshots_SkipsLogIfNothingChanged() {
        Project project = new Project();
        project.setId(1L);
        project.setName("Gamma");
        project.setStatus(Status.On_hold);

        ProjectLog previousLog = new ProjectLog();
        previousLog.setProjectId(1L);
        previousLog.setProjectName("Gamma");
        previousLog.setStatus(Status.On_hold);
        previousLog.setContributorCount(2);
        previousLog.setSnapshotTime(LocalDateTime.now().minusDays(1));

        when(projectRepository.findAll()).thenReturn(List.of(project));
        when(projectLogRepository.countContributorsByProjectId(1L)).thenReturn(2);
        when(projectLogRepository.findTopByProjectIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.of(previousLog));

        reportingService.takeDailyProjectSnapshots();

        verify(projectLogRepository, never()).save(any());
    }

    @Test
    void testTakeDailyEventSnapshots_CreatesNewLogIfNoPreviousExists() {
        Event event = new Event();
        event.setId(1L);
        event.setTitle("Hackathon");
        event.setStartTime(LocalDateTime.now());
        event.setEndTime(LocalDateTime.now().plusHours(8));
        event.setOrganizer("Alice");
        event.setStatus(EventStatus.active);

        when(eventRepository.findAll()).thenReturn(List.of(event));
        when(eventLogRepository.countParticipantsByEventId(1L)).thenReturn(10);
        when(eventLogRepository.findTopByEventIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.empty());

        reportingService.takeDailyEventSnapshots();

        verify(eventLogRepository, times(1)).save(any(EventLog.class));
    }

    @Test
    void testTakeDailyEventSnapshots_CreatesNewLogIfEventChanged() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(5);

        Event event = new Event();
        event.setId(1L);
        event.setTitle("Conference");
        event.setStartTime(start);
        event.setEndTime(end);
        event.setOrganizer("Bob");
        event.setStatus(EventStatus.passed);

        EventLog previousLog = new EventLog();
        previousLog.setEventId(1L);
        previousLog.setEventTitle("Conference");
        previousLog.setEventStartTime(start);
        previousLog.setEventEndTime(end);
        previousLog.setParticipantsCount(15);
        previousLog.setEventOrganizer("Bob");
        previousLog.setEventStatus(EventStatus.active);
        previousLog.setSnapshotTime(LocalDateTime.now().minusDays(1));

        when(eventRepository.findAll()).thenReturn(List.of(event));
        when(eventLogRepository.countParticipantsByEventId(1L)).thenReturn(20);
        when(eventLogRepository.findTopByEventIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.of(previousLog));

        reportingService.takeDailyEventSnapshots();

        verify(eventLogRepository, times(1)).save(any(EventLog.class));
    }

    @Test
    void testTakeDailyEventSnapshots_SkipsLogIfNothingChanged() {
        LocalDateTime start = LocalDateTime.of(2025, 6, 1, 9, 0);
        LocalDateTime end = start.plusHours(8);

        Event event = new Event();
        event.setId(1L);
        event.setTitle("Workshop");
        event.setStartTime(start);
        event.setEndTime(end);
        event.setOrganizer("Charlie");
        event.setStatus(EventStatus.planned);

        EventLog previousLog = new EventLog();
        previousLog.setEventId(1L);
        previousLog.setEventTitle("Workshop");
        previousLog.setEventStartTime(start);
        previousLog.setEventEndTime(end);
        previousLog.setParticipantsCount(12);
        previousLog.setEventOrganizer("Charlie");
        previousLog.setEventStatus(EventStatus.planned);
        previousLog.setSnapshotTime(LocalDateTime.now().minusDays(1));

        when(eventRepository.findAll()).thenReturn(List.of(event));
        when(eventLogRepository.countParticipantsByEventId(1L)).thenReturn(12);
        when(eventLogRepository.findTopByEventIdOrderBySnapshotTimeDesc(1L)).thenReturn(Optional.of(previousLog));

        reportingService.takeDailyEventSnapshots();

        verify(eventLogRepository, never()).save(any());
    }


}
