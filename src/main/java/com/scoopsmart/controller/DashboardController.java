package com.scoopsmart.controller;

import com.scoopsmart.dto.OrderResponse;
import com.scoopsmart.dto.UserResponse;
import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.CustomerOrder;
import com.scoopsmart.model.Role;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.OrderRepository;
import com.scoopsmart.repository.UserRepository;
import com.scoopsmart.service.AccessService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final AccessService access;
    private final OrderRepository orders;
    private final UserRepository users;
    private final com.scoopsmart.service.NotificationService notices;

    public DashboardController(AccessService access, OrderRepository orders, UserRepository users,
            com.scoopsmart.service.NotificationService notices) {
        this.notices = notices;
        this.access = access;
        this.orders = orders;
        this.users = users;
    }

    /** Staff see orders to prepare; delivery sees ready orders and their own. */
    @GetMapping("/work/orders")
    public List<OrderResponse> queue(HttpSession session) {
        User user = access.require(session, Role.STAFF, Role.DELIVERY);
        return orders.findAll().stream()
                .filter(order -> visibleTo(user, order))
                .map(OrderResponse::from)
                .toList();
    }

    @PostMapping("/work/orders/{id}/advance")
    public OrderResponse advance(@PathVariable Long id, HttpSession session) {
        User user = access.require(session, Role.STAFF, Role.DELIVERY);
        CustomerOrder order = orders.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        boolean allowed = visibleTo(user, order)
                && (user.getRole() == Role.STAFF ? order.getStatus() == 0
                        : order.getStatus() == 1 || order.getStatus() == 2);
        if (!allowed) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot update this order now.");
        }
        order.advance();
        CustomerOrder saved = orders.save(order);
        String[] news = {"is received", "is being prepared", "is out for delivery", "has been delivered"};
        String message = "Order #" + id + " " + news[saved.getStatus()] + ".";
        notices.toUser(saved.getEmail(), message);
        notices.toRoles(message, Role.ADMIN);
        return OrderResponse.from(saved);
    }

    @GetMapping("/work/couriers")
    public List<UserResponse> couriers(HttpSession session) {
        access.require(session, Role.STAFF);
        return users.findByRole(Role.DELIVERY).stream().map(UserResponse::from).toList();
    }

    @PostMapping("/work/orders/{id}/assign/{courierId}")
    public OrderResponse assign(@PathVariable Long id, @PathVariable Long courierId, HttpSession session) {
        access.require(session, Role.STAFF);
        CustomerOrder order = orders.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        User courier = users.findById(courierId)
                .filter(user -> user.getRole() == Role.DELIVERY)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Delivery person not found."));
        if (order.getStatus() != 1) {
            throw new ApiException(HttpStatus.CONFLICT, "Only prepared orders can be assigned.");
        }
        order.assignCourier(courier.getEmail());
        notices.toUser(courier.getEmail(), "Order #" + id + " is assigned to you.");
        notices.toUser(order.getEmail(), courier.getName() + " will deliver order #" + id + ".");
        notices.toRoles("Order #" + id + " assigned to " + courier.getName() + ".", Role.ADMIN);
        return OrderResponse.from(orders.save(order));
    }

    @GetMapping("/admin/orders")
    public List<OrderResponse> allOrders(HttpSession session) {
        access.require(session, Role.ADMIN);
        return orders.findAll().stream().map(OrderResponse::from).toList();
    }

    @GetMapping("/owner/orders")
    public List<OrderResponse> sales(HttpSession session) {
        access.require(session, Role.OWNER);
        return orders.findAll().stream().map(OrderResponse::from).toList();
    }

    private static boolean visibleTo(User user, CustomerOrder order) {
        if (user.getRole() == Role.STAFF) {
            return order.getStatus() <= 1;
        }
        return user.getEmail().equals(order.getCourier());
    }

    @GetMapping("/admin/summary")
    public Map<String, Object> summary(HttpSession session) {
        access.require(session, Role.ADMIN);
        return Map.of("users", users.findAll().stream().map(UserResponse::from).toList());
    }

    @PostMapping("/admin/users/{id}/role/{role}")
    public UserResponse changeRole(@PathVariable Long id, @PathVariable Role role, HttpSession session) {
        User admin = access.require(session, Role.ADMIN);
        if (admin.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot change your own role.");
        }
        User user = users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        user.setRole(role);
        return UserResponse.from(users.save(user));
    }
}
