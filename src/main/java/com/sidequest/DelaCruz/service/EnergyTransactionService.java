package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.EnergyTransactions;
import com.sidequest.DelaCruz.repository.EnergyTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnergyTransactionService {

    private final EnergyTransactionRepository repo;

    public EnergyTransactionService(EnergyTransactionRepository repo) {
        this.repo = repo;
    }

    public List<EnergyTransactions> history(Integer userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long balance(Integer userId) {
        Integer sum = repo.sumChangeByUserId(userId);
        return sum == null ? 0 : sum;
    }

    @Transactional
    public EnergyTransactions record(EnergyTransactions body) {
        body.setId(0);
        return repo.save(body);
    }
}
