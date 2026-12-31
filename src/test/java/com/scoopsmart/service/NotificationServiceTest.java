
package com.scoopsmart.service;

import com.scoopsmart.model.Notification;
import com.scoopsmart.model.Role;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.NotificationRepository;
import com.scoopsmart.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private NotificationRepository notifications;
    private UserRepository users;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        notifications = mock(NotificationRepository.class);
        users = mock(UserRepository.class);
        service = new NotificationService(notifications, users);
    }

    @Test
    void shouldSendNotificationToUser() {
        service.toUser("user@example.com", "Your order is ready");

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        verify(notifications).save(captor.capture());

        assertEquals("Your order is ready", captor.getValue().getMessage());
        assertTrue(captor.getValue().getCreatedAt() > 0);
    }

    @Test
    void shouldSendNotificationsToAllUsersWithRole() {
        User first = new User("Staff One", "staff1@example.com", "hash1");
        User second = new User("Staff Two", "staff2@example.com", "hash2");

        when(users.findByRole(Role.STAFF)).thenReturn(List.of(first, second));

        service.toRoles("New staff announcement", Role.STAFF);

        verify(users).findByRole(Role.STAFF);
        verify(notifications, times(2)).save(any(Notification.class));
    }

    @Test
    void shouldNotSendNotificationsWhenRoleHasNoUsers() {
        when(users.findByRole(Role.DELIVERY)).thenReturn(List.of());

        service.toRoles("Delivery update", Role.DELIVERY);

        verify(users).findByRole(Role.DELIVERY);
        verifyNoInteractions(notifications);
    }

    @Test
    void shouldNotifyUsersAcrossMultipleRoles() {
        User staff = new User("Staff", "staff@example.com", "hash1");
        User owner = new User("Owner", "owner@example.com", "hash2");

        when(users.findByRole(Role.STAFF)).thenReturn(List.of(staff));
        when(users.findByRole(Role.OWNER)).thenReturn(List.of(owner));

        service.toRoles("System announcement", Role.STAFF, Role.OWNER);

        verify(notifications, times(2)).save(any(Notification.class));
    }
}
