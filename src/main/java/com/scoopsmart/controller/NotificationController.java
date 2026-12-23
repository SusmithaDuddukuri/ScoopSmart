package com.scoopsmart.controller;

import com.scoopsmart.model.Notification;
import com.scoopsmart.model.Role;
import com.scoopsmart.repository.NotificationRepository;
import com.scoopsmart.service.AccessService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository notifications;
    private final AccessService access;

    public NotificationController(NotificationRepository notifications, AccessService access) {
        this.notifications = notifications;
        this.access = access;
    }

    @GetMapping
    public List<Notification> mine(HttpSession session) {
        String email = access.require(session, Role.values()).getEmail();
        return notifications.findTop30ByEmailOrderByIdDesc(email);
    }

    @PostMapping("/read")
    public void markRead(HttpSession session) {
        List<Notification> list = mine(session);
        list.forEach(Notification::markSeen);
        notifications.saveAll(list);
    }
}
