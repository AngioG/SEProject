package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.service.ReportingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ReportingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportingService reportingService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_batches"),
                new SimpleGrantedAuthority("manage_products"),
                new SimpleGrantedAuthority("manage_projects"),
                new SimpleGrantedAuthority("manage_events")
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken("testUser", null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    // ✅ SUCCESS SCENARIOS

    @Test
    void testGetFullInventoryCsv_Success() throws Exception {
        String mockCsv = "Product ID, Name, Quantity\n1, Widget, 10";
        when(reportingService.generateFullProductBatchCsv()).thenReturn(mockCsv);

        mockMvc.perform(get("/api/reporting/StockReport"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"StockReport.csv\""))
                .andExpect(content().contentType(MediaType.TEXT_PLAIN))
                .andExpect(content().string(mockCsv));
    }

    @Test
    void testGetProjectProgressCsv_Success() throws Exception {
        String mockCsv = "Project ID, Name, Status\n1, Project Alpha, In Progress";
        when(reportingService.generateProjectProgressCsv()).thenReturn(mockCsv);

        mockMvc.perform(get("/api/reporting/ProjectReport"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"ProjectProgress.csv\""))
                .andExpect(content().contentType(MediaType.TEXT_PLAIN))
                .andExpect(content().string(mockCsv));
    }

    @Test
    void testGetEventProgressCsv_Success() throws Exception {
        String mockCsv = "Event ID, Title, Status\n1, Hackathon, Completed";
        when(reportingService.generateEventProgressCsv()).thenReturn(mockCsv);

        mockMvc.perform(get("/api/reporting/EventReport"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"EventProgress.csv\""))
                .andExpect(content().contentType(MediaType.TEXT_PLAIN))
                .andExpect(content().string(mockCsv));
    }

    // ✅ FAILURE SCENARIOS

    @Test
    void testGetFullInventoryCsv_Failure() throws Exception {
        when(reportingService.generateFullProductBatchCsv()).thenThrow(new RuntimeException("Internal error"));

        mockMvc.perform(get("/api/reporting/StockReport"))
                .andExpect(status().isInternalServerError())
                .andExpect(status().reason("Failed to generate full inventory report"));
    }

    @Test
    void testGetProjectProgressCsv_Failure() throws Exception {
        when(reportingService.generateProjectProgressCsv()).thenThrow(new RuntimeException("Internal error"));

        mockMvc.perform(get("/api/reporting/ProjectReport"))
                .andExpect(status().isInternalServerError())
                .andExpect(status().reason("Failed to generate full inventory report"));
    }

    @Test
    void testGetEventProgressCsv_Failure() throws Exception {
        when(reportingService.generateEventProgressCsv()).thenThrow(new RuntimeException("Internal error"));

        mockMvc.perform(get("/api/reporting/EventReport"))
                .andExpect(status().isInternalServerError())
                .andExpect(status().reason("Failed to generate full inventory report"));
    }
}
