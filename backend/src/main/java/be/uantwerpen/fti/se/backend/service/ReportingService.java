package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.report.BatchModificationLog;
import be.uantwerpen.fti.se.backend.model.report.ProjectLog;
import be.uantwerpen.fti.se.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import be.uantwerpen.fti.se.backend.model.users.User;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportingService {
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private StockLogRepository logRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectLogRepository projectLogRepository;

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }

    public String generateFullProductBatchCsv() {
        List<BatchModificationLog> logs = logRepository.findAll();

        logs.sort(Comparator
                .comparing(BatchModificationLog::getProductName)
                .thenComparing(BatchModificationLog::getBatchId)
                .thenComparing(BatchModificationLog::getTimestamp));

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        pw.println("Product ID,Product Name,Tags,Batch ID,Batch Name,Purchase Date,Expiration Date,Modification Type,Modification Date,Quantity Change,New Quantity,Purchase Price");

        for (BatchModificationLog log : logs) {
            Batch batch = batchRepository.findById(log.getBatchId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found with ID: " + log.getBatchId()));

            Product product = productRepository.findById(log.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID: " + log.getProductId()));


            String tags = product.getTags().stream()
                    .map(Tag::getName)
                    .collect(Collectors.joining(";"));

            pw.printf(Locale.US, "%d,\"%s\",\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%+d,%d,%.2f%n",
                    product.getId(),
                    escapeCsv(product.getName()),
                    escapeCsv(tags),
                    batch.getId(),
                    "Batch-" + batch.getId(),
                    batch.getPurchaseDate(),
                    batch.getExpirationDate() != null ? batch.getExpirationDate().toString() : "",
                    log.getModificationType(),
                    log.getTimestamp().toString(),
                    log.getQuantityChange(),
                    log.getNewQuantity(),
                    batch.getPurchasePrice()
            );

        }

        return sw.toString();
    }
    public String generateProjectProgressCsv() {
        List<ProjectLog> logs = projectLogRepository.findAll();

        // Optional: sort logs by project ID and timestamp
        logs.sort(Comparator
                .comparing(ProjectLog::getProjectId)
                .thenComparing(ProjectLog::getSnapshotTime));

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        pw.println("Project ID,Project Name,Status,Contributor Count,Snapshot Time");

        for (ProjectLog log : logs) {
            pw.printf(Locale.US, "%d,\"%s\",\"%s\",%d,\"%s\"%n",
                    log.getProjectId(),
                    escapeCsv(log.getProjectName()),
                    log.getStatus().toString(),
                    log.getContributorCount(),
                    log.getSnapshotTime().toString()
            );
        }

        return sw.toString();
    }

    @Scheduled(cron = "0 0 0 * * ?", zone = "Europe/Brussels")
    public void takeDailyProjectSnapshots() {
        List<Project> projects = (List<Project>) projectRepository.findAll();

        for (Project project : projects) {
            int contributorCount = projectLogRepository.countContributorsByProjectId(project.getId());

            // Get the most recent log for this project
            Optional<ProjectLog> latestLogOpt = projectLogRepository.findTopByProjectIdOrderBySnapshotTimeDesc(project.getId());

            boolean hasChanged = latestLogOpt
                    .map(log ->
                            !log.getProjectName().equals(project.getName()) ||
                                    log.getStatus() != project.getStatus() ||
                                    log.getContributorCount() != contributorCount
                    )
                    .orElse(true); // No previous log, must create

            if (hasChanged) {
                ProjectLog newLog = new ProjectLog(
                        project.getId(),
                        project.getName(),
                        project.getStatus(),
                        contributorCount,
                        LocalDateTime.now()
                );
                projectLogRepository.save(newLog);
            }
        }
    }
}
