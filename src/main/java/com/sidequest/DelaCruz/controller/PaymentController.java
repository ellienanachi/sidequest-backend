package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.Payments;
import com.sidequest.DelaCruz.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    // GET /api/payments/payer/1
    @GetMapping("/payer/{payerId}")
    public List<Payments> forPayer(@PathVariable Integer payerId) {
        return service.forPayer(payerId);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payments create(@Valid @RequestBody Payments body) {
        return service.create(body);
    }

    @PatchMapping("/{id}/status")
    public Payments changeStatus(@PathVariable Integer id, @Valid @RequestBody StatusRequest req) {
        return service.changeStatus(id, req.status());
    }
}
