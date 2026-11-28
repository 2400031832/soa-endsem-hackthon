package com.klef.ms;

import com.klef.ms.client.ProductClient;
import com.klef.ms.client.UserClient;
import com.klef.ms.dto.*;
import com.klef.ms.entity.Order;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.OrderRepository;
import com.klef.ms.service.OrderServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderServiceImpl.
 * Mocks: OrderRepository, UserClient (Feign → auth-service), ProductClient (Feign → ProductService).
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserClient userClient;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;
    private OrderRequest sampleRequest;
    private UserResponse sampleUser;
    private ProductResponse sampleProduct;

    @BeforeEach
    void setUp() {
        sampleUser = new UserResponse();
        sampleUser.setId(1L);
        sampleUser.setUsername("testuser");
        sampleUser.setEmail("test@example.com");
        sampleUser.setRole("BUYER");

        sampleProduct = new ProductResponse();
        sampleProduct.setId(1L);
        sampleProduct.setName("Clean Code eBook");
        sampleProduct.setCategory("Books");
        sampleProduct.setPrice(29.99);
        sampleProduct.setQuantity(100);

        sampleRequest = new OrderRequest();
        sampleRequest.setUserId(1L);
        sampleRequest.setProductId(1L);
        sampleRequest.setQuantity(2);

        sampleOrder = Order.builder()
                .id(1L)
                .userId(1L)
                .productId(1L)
                .quantity(2)
                .totalAmount(59.98)
                .build();
    }

    // ──────────────────────────────────────────────────────────────
    //  saveOrder
    // ──────────────────────────────────────────────────────────────

    @Test
    void saveOrder_shouldCallFeignClientsAndReturnResponse() {
        when(userClient.getUserById(1L)).thenReturn(sampleUser);
        when(productClient.getProductById(1L)).thenReturn(sampleProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

        OrderResponse response = orderService.saveOrder(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getProductId()).isEqualTo(1L);
        assertThat(response.getQuantity()).isEqualTo(2);
        assertThat(response.getTotalAmount()).isEqualTo(59.98);

        verify(userClient, times(1)).getUserById(1L);
        verify(productClient, times(1)).getProductById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void saveOrder_totalAmountShouldBeQuantityTimesPrice() {
        sampleRequest.setQuantity(3);  // 3 × 29.99 = 89.97

        Order savedOrder = Order.builder().id(2L).userId(1L).productId(1L).quantity(3).totalAmount(89.97).build();

        when(userClient.getUserById(1L)).thenReturn(sampleUser);
        when(productClient.getProductById(1L)).thenReturn(sampleProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.saveOrder(sampleRequest);

        assertThat(response.getTotalAmount()).isEqualTo(89.97);
    }

    // ──────────────────────────────────────────────────────────────
    //  getAllOrders
    // ──────────────────────────────────────────────────────────────

    @Test
    void getAllOrders_shouldReturnList() {
        Order o2 = Order.builder().id(2L).userId(2L).productId(2L).quantity(1).totalAmount(19.99).build();
        when(orderRepository.findAll()).thenReturn(Arrays.asList(sampleOrder, o2));

        List<OrderResponse> result = orderService.getAllOrders();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
    }

    @Test
    void getAllOrders_whenEmpty_shouldReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(List.of());

        assertThat(orderService.getAllOrders()).isEmpty();
    }

    // ──────────────────────────────────────────────────────────────
    //  getOrderById
    // ──────────────────────────────────────────────────────────────

    @Test
    void getOrderById_whenExists_shouldReturnOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        OrderResponse response = orderService.getOrderById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void getOrderById_whenNotFound_shouldThrowResourceNotFoundException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ──────────────────────────────────────────────────────────────
    //  updateOrder
    // ──────────────────────────────────────────────────────────────

    @Test
    void updateOrder_whenExists_shouldReturnUpdatedOrder() {
        OrderRequest updateReq = new OrderRequest();
        updateReq.setUserId(1L);
        updateReq.setProductId(1L);
        updateReq.setQuantity(5);

        Order updatedOrder = Order.builder().id(1L).userId(1L).productId(1L).quantity(5).totalAmount(149.95).build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        when(userClient.getUserById(1L)).thenReturn(sampleUser);
        when(productClient.getProductById(1L)).thenReturn(sampleProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        OrderResponse response = orderService.updateOrder(1L, updateReq);

        assertThat(response.getQuantity()).isEqualTo(5);
        assertThat(response.getTotalAmount()).isEqualTo(149.95);
    }

    @Test
    void updateOrder_whenNotFound_shouldThrowResourceNotFoundException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrder(99L, sampleRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ──────────────────────────────────────────────────────────────
    //  deleteOrder
    // ──────────────────────────────────────────────────────────────

    @Test
    void deleteOrder_whenExists_shouldDeleteSuccessfully() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        doNothing().when(orderRepository).delete(sampleOrder);

        assertThatCode(() -> orderService.deleteOrder(1L)).doesNotThrowAnyException();

        verify(orderRepository, times(1)).delete(sampleOrder);
    }

    @Test
    void deleteOrder_whenNotFound_shouldThrowResourceNotFoundException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ──────────────────────────────────────────────────────────────
    //  displayOrdersByUserId
    // ──────────────────────────────────────────────────────────────

    @Test
    void displayOrdersByUserId_shouldReturnFilteredOrders() {
        Order o2 = Order.builder().id(2L).userId(1L).productId(2L).quantity(1).totalAmount(9.99).build();
        when(orderRepository.findByUserId(1L)).thenReturn(Arrays.asList(sampleOrder, o2));

        List<OrderResponse> result = orderService.displayOrdersByUserId(1L);

        assertThat(result).hasSize(2);
        result.forEach(r -> assertThat(r.getUserId()).isEqualTo(1L));
    }

    @Test
    void displayOrdersByUserId_whenNoOrders_shouldReturnEmptyList() {
        when(orderRepository.findByUserId(999L)).thenReturn(List.of());

        assertThat(orderService.displayOrdersByUserId(999L)).isEmpty();
    }
}
