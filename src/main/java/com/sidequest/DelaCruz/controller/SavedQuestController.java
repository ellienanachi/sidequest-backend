package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.SavedQuests;
import com.sidequest.DelaCruz.service.SavedQuestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved-quests")
public class SavedQuestController {

    private final SavedQuestService service;

    public SavedQuestController(SavedQuestService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public List<SavedQuests> listForUser(@PathVariable Integer userId) {
        return service.listForUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedQuests save(@Valid @RequestBody SavedQuests body) {
        return service.save(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Integer id) {
        service.remove(id);
    }
}
