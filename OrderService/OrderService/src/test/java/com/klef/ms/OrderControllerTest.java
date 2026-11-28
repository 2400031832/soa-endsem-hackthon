package com.klef.ms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.controller.OrderController;
import com.klef.ms.dto.OrderRequest;
import com.klef.ms.dto.OrderResponse;
import com.klef.ms.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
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
 * Controller-layer standalone unit tests for OrderController using MockMvc.
 */
@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
    }

    @Test
    void home_returnsGreeting() throws Exception {
        mockMvc.perform(get("/order/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Order Service Project"));
    }

    @Test
    void saveOrder_validRequest_returns201() throws Exception {
        OrderRequest req = new OrderRequest();
        req.setUserId(1L);
        req.setProductId(2L);
        req.setQuantity(3);

        OrderResponse resp = OrderResponse.builder()
                .id(10L)
                .userId(1L)
                .productId(2L)
                .quantity(3)
                .totalAmount(89.97)
                .build();

        when(orderService.saveOrder(any())).thenReturn(resp);

        mockMvc.perform(post("/order/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.productId").value(2))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalAmount").value(89.97));
    }

    @Test
    void getAllOrders_returns200WithList() throws Exception {
        List<OrderResponse> list = Arrays.asList(
                OrderResponse.builder().id(1L).userId(1L).productId(1L).quantity(1).totalAmount(20.0).build(),
                OrderResponse.builder().id(2L).userId(2L).productId(2L).quantity(2).totalAmount(40.0).build()
        );
        when(orderService.getAllOrders()).thenReturn(list);

        mockMvc.perform(get("/order/displayall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getOrdersByUserId_returnsFilteredList() throws Exception {
        List<OrderResponse> list = List.of(
                OrderResponse.builder().id(1L).userId(5L).productId(1L).quantity(1).totalAmount(15.0).build()
        );
        when(orderService.displayOrdersByUserId(5L)).thenReturn(list);

        mockMvc.perform(get("/order/displaybyuserid").param("userid", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(5));
    }

    @Test
    void getOrderById_returns200() throws Exception {
        OrderResponse resp = OrderResponse.builder()
                .id(1L)
                .userId(1L)
                .productId(2L)
                .quantity(1)
                .totalAmount(25.0)
                .build();
        when(orderService.getOrderById(1L)).thenReturn(resp);

        mockMvc.perform(get("/order/display/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.totalAmount").value(25.0));
    }

    @Test
    void updateOrder_validRequest_returns200() throws Exception {
        OrderRequest req = new OrderRequest();
        req.setUserId(1L);
        req.setProductId(2L);
        req.setQuantity(4);

        OrderResponse resp = OrderResponse.builder()
                .id(1L)
                .userId(1L)
                .productId(2L)
                .quantity(4)
                .totalAmount(100.0)
                .build();
        when(orderService.updateOrder(eq(1L), any())).thenReturn(resp);

        mockMvc.perform(put("/order/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(4))
                .andExpect(jsonPath("$.totalAmount").value(100.0));
    }

    @Test
    void deleteOrder_returns200() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/order/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Order deleted successfully."));
    }
}
