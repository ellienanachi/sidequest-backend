package com.sidequest.Daugdaug.repository;

import com.sidequest.Daugdaug.entity.StudentVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentVerificationRepository extends JpaRepository<StudentVerification, Integer> {
    Optional<StudentVerification> findByUsersId(int userId);
}
