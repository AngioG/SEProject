package be.uantwerpen.fti.se.backend.controllerTest;

import be.uantwerpen.fti.se.backend.controller.TagController;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.service.TagService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TagController.class)
@AutoConfigureMockMvc(addFilters = false)
class TagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TagService tagService;

//    @Test
//    void testGetAllTags() throws Exception {
//        Tag tag = new Tag();
//        tag.setName("Sample");
//        when(tagService.findAll()).thenReturn(List.of(tag));
//
//        mockMvc.perform(get("/tags"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].name").value("Sample"));
//    }
}