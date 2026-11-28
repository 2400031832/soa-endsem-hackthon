package com.klef.ms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.client.ProductClient;
import com.klef.ms.client.UserClient;
import com.klef.ms.dto.OrderRequest;
import com.klef.ms.dto.OrderResponse;
import com.klef.ms.dto.ProductResponse;
import com.klef.ms.dto.UserResponse;
import com.klef.ms.entity.Order;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.OrderRepository;

@Service
public class OrderServiceImpl implements OrderService 
{
    private final OrderRepository repository;
    private final UserClient userClient;
    private final ProductClient productClient;

    public OrderServiceImpl(OrderRepository repository, UserClient userClient, ProductClient productClient) {
        this.repository = repository;
        this.userClient = userClient;
        this.productClient = productClient;
    }
    

    @Override
    public OrderResponse saveOrder(OrderRequest request) 
    {
        UserResponse user = userClient.getUserById(request.getUserId());
        
        ProductResponse product = productClient.getProductById(request.getProductId());
        
        Order order = Order.builder().userId(user.getId()).productId(product.getId())
        		.quantity(request.getQuantity()).totalAmount(request.getQuantity()*product.getPrice()).build();
        Order savedorder = repository.save(order);
        return mapToResponse(savedorder);
        
    }

    @Override
    public List<OrderResponse> getAllOrders() 
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderById(Long id) 
    {
        Order order = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id : " + id));

        return mapToResponse(order);
    }

    @Override
    public OrderResponse updateOrder(Long id, OrderRequest request) 
    {
        Order order = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id : " + id));
        
        
        UserResponse user = userClient.getUserById(request.getUserId());
        
        ProductResponse product = productClient.getProductById(request.getProductId());

        order.setUserId(user.getId());
        order.setProductId(product.getId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(request.getQuantity()*product.getPrice());

        Order updatedOrder = repository.save(order);

        
        return mapToResponse(updatedOrder);
        
    }

    @Override
    public void deleteOrder(Long id) 
    {
        Order order = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id : " + id));

        repository.delete(order);
    }

    private OrderResponse mapToResponse(Order order) 
    {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .adminRemarks(order.getAdminRemarks())
                .build();
    }

	@Override
	public List<OrderResponse> displayOrdersByUserId(Long userid)
	{
		return repository.findByUserId(userid)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
		
		
	}
}
