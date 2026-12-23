package com.scoopsmart.repository;

import com.scoopsmart.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop30ByEmailOrderByIdDesc(String email);
}
