package com.example.project.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.PageResult;
import com.example.project.entity.OrderEntity;
import com.example.project.entity.OrderItemEntity;
import com.example.project.entity.OrderStatus;
import com.example.project.entity.ProductEntity;
import com.example.project.entity.Role;
import com.example.project.entity.UserEntity;
import com.example.project.repository.OrderItemRepository;
import com.example.project.repository.OrderRepository;
import com.example.project.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    /**
     * Place an order. quantities maps productId -> qty.
     */
    @Transactional
    public OrderEntity placeOrder(UserEntity customer, Map<Long, Integer> quantities) {
        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Only customers can place orders");
        }

        // Filter out zero-qty entries
        quantities.entrySet().removeIf(e -> e.getValue() == null || e.getValue() <= 0);

        if (quantities.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        BigDecimal total = BigDecimal.ZERO;
        OrderEntity order = new OrderEntity(customer, LocalDateTime.now(), OrderStatus.NEW, BigDecimal.ZERO);
        orderRepository.save(order);

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            ProductEntity product = productRepository.findById(entry.getKey());
            if (product == null || !product.isActive()) {
                throw new IllegalArgumentException("Product not found or inactive: " + entry.getKey());
            }

            int qty = entry.getValue();
            if (product.getStockQty() < qty) {
                throw new IllegalArgumentException("Not enough stock for " + product.getName()
                        + " (available: " + product.getStockQty() + ")");
            }

            // Capture price at purchase time
            BigDecimal unitPrice = product.getPrice();
            OrderItemEntity item = new OrderItemEntity(order, product, qty, unitPrice);
            orderItemRepository.save(item);

            // Decrement stock
            product.setStockQty(product.getStockQty() - qty);
            productRepository.save(product);

            total = total.add(unitPrice.multiply(BigDecimal.valueOf(qty)));
        }

        order.setTotal(total);
        orderRepository.save(order);

        return order;
    }

    @Transactional
    public OrderEntity placeOrderFromParams(UserEntity customer, Map<String, String> allParams) {
        Map<Long, Integer> quantities = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("qty_")) {
                try {
                    long productId = Long.parseLong(entry.getKey().substring(4));
                    int qty = Integer.parseInt(entry.getValue());
                    if (qty > 0) {
                        quantities.put(productId, qty);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return placeOrder(customer, quantities);
    }

    public PageResult<OrderEntity> findByCustomer(Long customerId, int page, int size) {
        List<OrderEntity> items = orderRepository.findByCustomerId(customerId, page, size);
        long totalItems = orderRepository.countByCustomerId(customerId);
        return new PageResult<>(items, totalItems, page, size);
    }

    public PageResult<OrderEntity> findAllPaged(int page, int size) {
        List<OrderEntity> items = orderRepository.findAllPaged(page, size);
        long totalItems = orderRepository.countAll();
        return new PageResult<>(items, totalItems, page, size);
    }

    public OrderEntity findById(Long id) {
        return orderRepository.findById(id);
    }

    public OrderEntity findByIdForUser(Long id, UserEntity caller) {
        OrderEntity order = orderRepository.findById(id);
        if (order == null) {
            return null;
        }
        if (caller.getRole() == Role.CUSTOMER && !order.getCustomer().getId().equals(caller.getId())) {
            throw new AccessDeniedException("You do not have access to this order");
        }
        return order;
    }

    public List<OrderItemEntity> findItemsByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Transactional
    public OrderEntity updateStatus(Long orderId, OrderStatus status) {
        OrderEntity order = orderRepository.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.FULFILLED) {
            throw new IllegalArgumentException("Cannot update a " + order.getStatus() + " order");
        }

        if (status == OrderStatus.CANCELLED) {
            List<OrderItemEntity> items = orderItemRepository.findByOrderId(orderId);
            for (OrderItemEntity item : items) {
                ProductEntity product = item.getProduct();
                product.setStockQty(product.getStockQty() + item.getQty());
                productRepository.save(product);
            }
        }

        order.setStatus(status);
        return orderRepository.save(order);
    }
}
