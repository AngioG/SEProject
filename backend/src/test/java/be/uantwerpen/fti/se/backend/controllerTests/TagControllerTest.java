package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.TagController;
import be.uantwerpen.fti.se.backend.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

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