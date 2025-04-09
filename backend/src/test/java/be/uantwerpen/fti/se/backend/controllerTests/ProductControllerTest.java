package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.ProductController;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = ProductController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "be\\.uantwerpen\\.fti\\.se\\.backend\\.security\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void testGetAllProducts() throws Exception {
        Product p = new Product("Banana", "A sweet yellow fruit");
        p.setId(1L);
        p.setImageUrl("https://example.com/banana.jpg");

        when(productService.getAllProducts()).thenReturn(List.of(p));

        mockMvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Banana"))
                .andExpect(jsonPath("$[0].description").value("A sweet yellow fruit"))
                .andExpect(jsonPath("$[0].imageUrl").value("https://example.com/banana.jpg"));
    }

    @Test
    void testGetProductPrice() throws Exception {
        when(productService.getCurrentPrice(1L)).thenReturn(3.99);

        mockMvc.perform(get("/products/1/price"))
                .andExpect(status().isOk())
                .andExpect(content().string("3.99"));
    }
}