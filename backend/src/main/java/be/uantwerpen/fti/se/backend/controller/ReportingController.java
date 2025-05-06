package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.service.ReportingService;
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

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

    @GetMapping("/ProjectReport/PDF")
    @PreAuthorize("hasAuthority('manage_projects')")
    public void downloadProjectPDF(@RequestParam("data") String cvsData, HttpServletResponse response) throws IOException
    {
        downloadPDF(response, cvsData, "project_report.pdf");
    }

    @GetMapping("/EventReport/PDF")
    @PreAuthorize("hasAuthority('manage_events')")
    public void downloadEventPDF(@RequestParam("data") String cvsData, HttpServletResponse response) throws IOException
    {
        downloadPDF(response, cvsData, "event_report.pdf");
    }

    @GetMapping("/StockReport/PDF")
    @PreAuthorize("hasAuthority('manage_batches') and hasAuthority('manage_products')")
    public void downloadStockPDF(@RequestParam("data") String cvsData, HttpServletResponse response) throws IOException
    {
        downloadPDF(response, cvsData, "stock_report.pdf");
    }

    private void downloadPDF(HttpServletResponse response, String cvsData, String name) throws IOException
    {
        String[] lines = cvsData.split("\n");
        String[] headers = lines[0].split(",");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + name + "\"");

        Document doc = new Document();

        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        PdfPTable table = new PdfPTable(headers.length);

        // Add headers
        for (String header : headers) {
            table.addCell(header);
        }

        // Add data rows
        for (int i = 1; i < lines.length; i++) {
            String[] row = lines[i].split(",");
            for (String cell : row) {
                table.addCell(cell);
            }
        }

        doc.add(table);
        doc.close();
    }
}
