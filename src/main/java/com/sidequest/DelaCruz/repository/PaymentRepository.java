package com.sidequest.DelaCruz.repository;


import com.sidequest.DelaCruz.entity.Payments;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payments, Integer> {

    List<Payments> findByPayerIdOrderByCreatedAtDesc(Integer payerId);

}
