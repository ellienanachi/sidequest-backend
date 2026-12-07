package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.Payments;
import com.sidequest.DelaCruz.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PaymentService {

    private static final Set<String> METHODS = Set.of("gcash", "maya", "qrph", "cod");

    // pending -> held ("Funded") -> released (paid out) or refunded. failed and released are final.
    private static final Map<String, Set<String>> TRANSITIONS = Map.of(
            "pending", Set.of("held", "failed"),
            "held", Set.of("released", "refunded"),
            "released", Set.of(),
            "refunded", Set.of(),
            "failed", Set.of()
    );

    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) {
        this.repo = repo;
    }

    public List<Payments> forPayer(Integer payerId) {
        return repo.findByPayerIdOrderByCreatedAtDesc(payerId);
    }

    public Payments create(Payments body) {
        if (!METHODS.contains(body.getMethod())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Method must be one of " + METHODS);
        }
        body.setId(0);
        body.setStatus("pending");
        return repo.save(body);
    }

    public Payments changeStatus(Integer id, String newStatus) {
        if (!TRANSITIONS.containsKey(newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be one of " + TRANSITIONS.keySet());
        }
        Payments p = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        Set<String> allowed = TRANSITIONS.get(p.getStatus());
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot change from " + p.getStatus() + " to " + newStatus + ". Allowed: " + allowed);
        }
        p.setStatus(newStatus);
        return repo.save(p);
    }
}
