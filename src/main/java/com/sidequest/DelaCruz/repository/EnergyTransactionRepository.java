package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.EnergyTransactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnergyTransactionRepository extends JpaRepository<EnergyTransactions, Integer> {

    List<EnergyTransactions> findByUserIdOrderByCreatedAtDesc(Integer userId);

    @Query("select coalesce(sum(e.change), 0) from EnergyTransactions e where e.userId = :userId")

    Integer sumChangeByUserId(@Param("userId") Integer userId);
}
