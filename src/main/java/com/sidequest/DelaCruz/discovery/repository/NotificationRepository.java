package com.sidequest.DelaCruz.discovery.repository;

import com.sidequest.DelaCruz.discovery.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

	List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
