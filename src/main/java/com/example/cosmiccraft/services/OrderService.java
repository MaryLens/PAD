package com.example.cosmiccraft.services;

import com.example.cosmiccraft.models.*;
import com.example.cosmiccraft.models.enums.OrderStatus;
import com.example.cosmiccraft.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;

    public Order createOrderFromCart(User user, Cart cart) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.NEW);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItems.add(orderItem);
        }
        order.setItems(orderItems);
        order.setTotal(cartService.calculateTotalPrice(cart));

        orderRepository.save(order);
        cart.getItems().clear();
        return order;
    }

    public void updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        orderRepository.save(order);
    }
    @Transactional
    public List<Order> findByUser(User user) {
        return orderRepository.findByUser(user);
    }

    public Order findById(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow();
    }
    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}
