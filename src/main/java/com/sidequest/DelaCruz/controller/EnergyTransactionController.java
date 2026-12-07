package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.EnergyTransactions;
import com.sidequest.DelaCruz.service.EnergyTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/energy-transactions")
public class EnergyTransactionController {

    private final EnergyTransactionService service;

    public EnergyTransactionController(EnergyTransactionService service) {
        this.service = service;
    }

    // GET /api/energy-transactions/user/1   (history, newest first)
    @GetMapping("/user/{userId}")
    public List<EnergyTransactions> history(@PathVariable Integer userId) {
        return service.history(userId);
    }

    // GET /api/energy-transactions/user/1/balance   -> { "balance": 8 }
    @GetMapping("/user/{userId}/balance")
    public Map<String, Long> balance(@PathVariable Integer userId) {
        return Map.of("balance", service.balance(userId));
    }

    // POST /api/energy-transactions   body: { "userId": 1, "change": -2, "reason": "quest_posted" }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnergyTransactions record(@Valid @RequestBody EnergyTransactions body) {
        return service.record(body);
    }
}
