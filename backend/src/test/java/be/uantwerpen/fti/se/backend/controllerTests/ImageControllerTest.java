package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.ImageController;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.service.ImageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(
        controllers = ImageController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "be\\.uantwerpen\\.fti\\.se\\.backend\\.security\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false) // disable security
public class ImageControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ImageService imageService;

    @Test
    void testGetImage() throws Exception
    {
        String imageName = "testImage.jpg";
        byte[] imageData = "imageData".getBytes();
        String contentType = "image/jpg";

        ImageData mockImage = new ImageData();
        mockImage.setName(imageName);
        mockImage.setImageData(imageData);
        mockImage.setType(contentType);

        when(imageService.getImageData(imageName)).thenReturn(mockImage);

        mockMvc.perform(get("/image/{name}", imageName))
                .andExpect(status().isOk())
                .andExpect(content().contentType(contentType))
                .andExpect(content().bytes(imageData));
    }
}
