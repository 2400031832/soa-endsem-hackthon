package com.klef.ms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.controller.ProductController;
import com.klef.ms.dto.ProductRequest;
import com.klef.ms.dto.ProductResponse;
import com.klef.ms.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller-layer standalone unit tests using MockMvc standalone setup.
 * Completely decoupled from Spring context, fast and lightweight.
 */
@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(productController, "port", "8002");
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
    }

    @Test
    void home_returnsGreeting() throws Exception {
        mockMvc.perform(get("/product/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Product Service Project"));
    }

    @Test
    void instance_returnsPortInfo() throws Exception {
        mockMvc.perform(get("/product/instance"))
                .andExpect(status().isOk())
                .andExpect(content().string("Product Service instance running on port: 8002"));
    }

    @Test
    void addProduct_validRequest_returns201() throws Exception {
        ProductRequest req = new ProductRequest();
        req.setName("eBook Pro");
        req.setCategory("Digital");
        req.setPrice(19.99);
        req.setQuantity(50);

        ProductResponse resp = ProductResponse.builder()
                .id(1L).name("eBook Pro").category("Digital").price(19.99).quantity(50).build();

        when(productService.saveProduct(any())).thenReturn(resp);

        mockMvc.perform(post("/product/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("eBook Pro"))
                .andExpect(jsonPath("$.price").value(19.99));
    }

    @Test
    void getAllProducts_returns200WithList() throws Exception {
        List<ProductResponse> list = Arrays.asList(
                ProductResponse.builder().id(1L).name("P1").category("C1").price(10.0).quantity(5).build(),
                ProductResponse.builder().id(2L).name("P2").category("C2").price(20.0).quantity(10).build()
        );
        when(productService.getAllProducts()).thenReturn(list);

        mockMvc.perform(get("/product/displayall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("P1"))
                .andExpect(jsonPath("$[1].name").value("P2"));
    }

    @Test
    void getProductById_returns200() throws Exception {
        ProductResponse resp = ProductResponse.builder()
                .id(1L).name("eBook").category("Digital").price(9.99).quantity(100).build();
        when(productService.getProductById(1L)).thenReturn(resp);

        mockMvc.perform(get("/product/display/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("eBook"));
    }

    @Test
    void updateProduct_validRequest_returns200() throws Exception {
        ProductRequest req = new ProductRequest();
        req.setName("Updated eBook");
        req.setCategory("Digital");
        req.setPrice(24.99);
        req.setQuantity(75);

        ProductResponse resp = ProductResponse.builder()
                .id(1L).name("Updated eBook").category("Digital").price(24.99).quantity(75).build();
        when(productService.updateProduct(eq(1L), any())).thenReturn(resp);

        mockMvc.perform(put("/product/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated eBook"))
                .andExpect(jsonPath("$.price").value(24.99));
    }

    @Test
    void deleteProduct_returns200WithMessage() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/product/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Product deleted successfully."));
    }
}
