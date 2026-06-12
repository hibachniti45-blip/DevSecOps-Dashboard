package com.example.devsecops;

import com.example.devsecops.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUsernameOrUsernameIsNullOrderByTimestampDesc(String username);
}
