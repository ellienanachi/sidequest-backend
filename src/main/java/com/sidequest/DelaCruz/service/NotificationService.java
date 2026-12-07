package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.Notifications;
import com.sidequest.DelaCruz.repository.NotificationsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationsRepository repo;

    public NotificationService(NotificationsRepository repo) {
        this.repo = repo;
    }

    public List<Notifications> listForUser(Integer userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long unreadCount(Integer userId) {
        return repo.countByUserIdAndIsReadFalse(userId);
    }

    public Notifications create(Notifications body) {
        body.setId(0);
        body.setRead(false);
        return repo.save(body);
    }

    // Used by OTHER services (for example when a quest acceptance changes status)
    public Notifications notifyUser(Integer userId, Integer questId, String type, String message) {
        Notifications n = new Notifications();
        n.setUserId(userId);
        n.setQuestId(questId);
        n.setType(type);
        n.setMessage(message);
        return repo.save(n);
    }

    public Notifications markRead(Integer id) {
        Notifications n = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        n.setRead(true);
        return repo.save(n);
    }
}
