package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.report.StockReportDTO;
import be.uantwerpen.fti.se.backend.service.ReportingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reporting")
public class ReportingController {

    @Autowired
    private ReportingService reportingService;

    @GetMapping("/StockReport")
    @PreAuthorize("hasAuthority('manage_batches') and hasAuthority('manage_products')")
    public ResponseEntity<String> getFullInventoryCsv() {
        try {
            String csv = reportingService.generateFullProductBatchCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment", "StockReport.csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate full inventory report", e);
        }
    }

    @GetMapping("/ProjectReport")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<String> getProjectProgressCsv() {
        try {
            String csv = reportingService.generateProjectProgressCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment", "ProjectProgress.csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate full inventory report", e);
        }

    }

    @GetMapping("/EventReport")
    @PreAuthorize("hasAnyAuthority('manage_events')")
    public ResponseEntity<String> getEventProgressCsv() {
        try {
            String csv = reportingService.generateEventProgressCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment", "EventProgress.csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate full inventory report", e);
        }
    }
}
