package com.scoopsmart.service;

import com.scoopsmart.model.Role;
import java.util.List;
import com.scoopsmart.dto.OrderRequest;
import com.scoopsmart.dto.OrderResponse;
import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.CustomerOrder;
import com.scoopsmart.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final FlavourService flavours;

    private final NotificationService notices;

    public OrderService(OrderRepository orders, FlavourService flavours, NotificationService notices) {
        this.notices = notices;
        this.orders = orders;
        this.flavours = flavours;
    }

    public OrderResponse place(String email, OrderRequest request) {
        int total = request.items().entrySet().stream()
                .mapToInt(item -> priceOf(item.getKey()) * item.getValue())
                .sum();
        CustomerOrder order = new CustomerOrder(email, request.name(), request.phone(),
                request.address(), request.items().toString(), total);
        CustomerOrder saved = orders.save(order);
        notices.toRoles("New order #" + saved.getId() + " from " + request.name() + ", ₹" + total,
                Role.STAFF, Role.OWNER, Role.ADMIN);
        notices.toUser(email, "Order #" + saved.getId() + " placed successfully.");
        return OrderResponse.from(saved);
    }

    public List<OrderResponse> history(String email) {
        return orders.findByEmailOrderByIdDesc(email).stream()
                .map(OrderResponse::from)
                .toList();
    }

    private int priceOf(String name) {
        return flavours.findByName(name)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown flavour: " + name))
                .price();
    }
}
