package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.service.QuestAcceptanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quest-acceptances")
public class QuestAcceptanceController {

    private final QuestAcceptanceService service;

    public QuestAcceptanceController(QuestAcceptanceService service) {
        this.service = service;
    }

    @GetMapping("/adventurer/{adventurerId}")
    public List<QuestAcceptance> forAdventurer(@PathVariable Integer adventurerId,
                                               @RequestParam(required = false) String status) {
        return service.forAdventurer(adventurerId, status);
    }

    @GetMapping("/quest/{questId}")
    public List<QuestAcceptance> forQuest(@PathVariable Integer questId) {
        return service.forQuest(questId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestAcceptance request(@Valid @RequestBody QuestAcceptance body) {
        return service.request(body);
    }

    @PatchMapping("/{id}/status")
    public QuestAcceptance changeStatus(@PathVariable Integer id, @Valid @RequestBody StatusRequest req) {
        return service.changeStatus(id, req.status());
    }
}
