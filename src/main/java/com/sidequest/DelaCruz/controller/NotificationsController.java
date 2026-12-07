package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.Notifications;
import com.sidequest.DelaCruz.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationsController {

    private final NotificationService service;

    public NotificationsController(NotificationService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public List<Notifications> listForUser(@PathVariable Integer userId) {
        return service.listForUser(userId);
    }

    @GetMapping("/user/{userId}/unread-count")
    public Map<String, Long> unreadCount(@PathVariable Integer userId) {
        return Map.of("count", service.unreadCount(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notifications create(@Valid @RequestBody Notifications body) {
        return service.create(body);
    }

    @PatchMapping("/{id}/read")
    public Notifications markRead(@PathVariable Integer id) {
        return service.markRead(id);
    }
}
