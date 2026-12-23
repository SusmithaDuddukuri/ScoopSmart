package com.scoopsmart.service;

import com.scoopsmart.model.Notification;
import com.scoopsmart.model.Role;
import com.scoopsmart.repository.NotificationRepository;
import com.scoopsmart.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserRepository users;

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    public void toUser(String email, String message) {
        notifications.save(new Notification(email, message));
    }

    public void toRoles(String message, Role... roles) {
        for (Role role : roles) {
            users.findByRole(role).forEach(user -> toUser(user.getEmail(), message));
        }
    }
}
