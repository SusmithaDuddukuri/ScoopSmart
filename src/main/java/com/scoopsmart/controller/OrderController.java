package com.scoopsmart.controller;

import com.scoopsmart.dto.OrderRequest;
import com.scoopsmart.dto.OrderResponse;
import com.scoopsmart.service.OrderService;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    public OrderResponse place(@Valid @RequestBody OrderRequest body, HttpSession session) {
        return orders.place(SessionUser.require(session), body);
    }

    @GetMapping
    public List<OrderResponse> history(HttpSession session) {
        return orders.history(SessionUser.require(session));
    }
}
