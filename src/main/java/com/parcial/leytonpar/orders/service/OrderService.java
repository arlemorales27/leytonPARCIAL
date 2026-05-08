package com.parcial.leytonpar.orders.service;

import com.parcial.leytonpar.inventory.service.InventoryService;
import com.parcial.leytonpar.orders.dto.OrderDTO;
import com.parcial.leytonpar.orders.model.Order;
import com.parcial.leytonpar.orders.repository.OrderRepository;
import com.parcial.leytonpar.products.model.Product;
import com.parcial.leytonpar.products.service.ProductService;
import com.parcial.leytonpar.shared.exception.ResourceNotFoundException;
import com.parcial.leytonpar.users.model.User;
import com.parcial.leytonpar.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductService productService;
    private final InventoryService inventoryService;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductService productService,
                        InventoryService inventoryService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    @Transactional("postgresTransactionManager")
    public OrderDTO.Response create(OrderDTO.Request request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));
        Product product = productService.findEntityById(request.getProductId());

        inventoryService.decreaseStockByProductId(product.getId(), request.getQuantity());

        BigDecimal unitPrice = product.getPrice();
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = new Order();
        order.setUser(user);
        order.setProductId(product.getId());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(unitPrice);
        order.setTotal(total);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public List<OrderDTO.Response> findAll() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public List<OrderDTO.Response> findByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public OrderDTO.Response findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional("postgresTransactionManager")
    public void delete(Long id) {
        orderRepository.delete(findEntityById(id));
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public Long findUserIdByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email))
                .getId();
    }

    private Order findEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private OrderDTO.Response toResponse(Order order) {
        OrderDTO.Response response = new OrderDTO.Response();
        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setProductId(order.getProductId());
        response.setQuantity(order.getQuantity());
        response.setUnitPrice(order.getUnitPrice());
        response.setTotal(order.getTotal());
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }
}
