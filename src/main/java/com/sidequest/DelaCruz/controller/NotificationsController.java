package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.Notifications;
import com.sidequest.DelaCruz.repository.NotificationsRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationsController {

    private final NotificationsRepository repo;

    public NotificationsController(NotificationsRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/user/{userId}")
    public List<Notifications> listForUser(@PathVariable Integer userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @GetMapping("/user/{userId}/unread-count")
    public Map<String, Integer> unreadCount(@PathVariable Integer userId) {
        return Map.of("count", repo.countByUserIdAndIsReadFalse(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notifications create(@Valid @RequestBody Notifications body) {
        body.setId(0);
        body.setRead(false);
        return repo.save(body);
    }

    // PATCH /api/notifications/5/read
    @PatchMapping("/{id}/read")
    public Notifications markRead(@PathVariable Integer id) {
        Notifications n = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        n.setRead(true);
        return repo.save(n);
    }
}
