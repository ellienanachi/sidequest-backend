package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.Notifications;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationsRepository extends JpaRepository<Notifications, Integer> {

    List<Notifications> findByUserIdOrderByCreatedAtDesc(Integer userId);

    Integer countByUserIdAndIsReadFalse(Integer userId);
}
