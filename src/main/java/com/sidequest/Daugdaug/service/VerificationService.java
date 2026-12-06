package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.StudentVerification;
import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.entity.VerificationEnums.VerificationStatus;
import com.sidequest.Daugdaug.repository.StudentVerificationRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class VerificationService {
    private final StudentVerificationRepository verificationRepository;
    private final UsersRepository usersRepository;

    public StudentVerification getVerification(int verificationId) {
        return findVerification(verificationId);
    }

    public StudentVerification getVerification(int verificationId, int adminId) {
        requireAdmin(adminId);
        return findVerification(verificationId);
    }

    public List<StudentVerification> listVerifications() {
        return verificationRepository.findAll();
    }

    public List<StudentVerification> listVerifications(int adminId) {
        requireAdmin(adminId);
        return verificationRepository.findAll();
    }

    @Transactional
    public StudentVerification approve(int verificationId, int adminId) {
        Users admin = requireAdmin(adminId);
        StudentVerification verification = findVerification(verificationId);
        verification.setStatus(VerificationStatus.APPROVED);
        verification.setReviewedBy(admin);
        verification.setReviewedAt(LocalDateTime.now());

        Users student = verification.getUsers();
        student.setStatus(Status.ACTIVE);
        usersRepository.save(student);
        return verificationRepository.save(verification);
    }

    @Transactional
    public StudentVerification reject(int verificationId, int adminId) {
        Users admin = requireAdmin(adminId);
        StudentVerification verification = findVerification(verificationId);
        verification.setStatus(VerificationStatus.DENIED);
        verification.setReviewedBy(admin);
        verification.setReviewedAt(LocalDateTime.now());

        verification.getUsers().setStatus(Status.PENDING);
        return verificationRepository.save(verification);
    }

    @Transactional
    public StudentVerification resubmit(int userId, String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new BadRequestException("Student ID photo is required");
        }
        Users student = usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        StudentVerification verification = verificationRepository.findByUsersId(userId)
                .orElseThrow(() -> new NotFoundException("Student verification for user " + userId + " not found"));
        if (verification.getStatus() != VerificationStatus.DENIED) {
            throw new BadRequestException("Only denied verifications can be resubmitted");
        }

        verification.setIdPhotoUrl(photoUrl.trim());
        verification.setStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        verification.setReviewedBy(null);
        verification.setReviewedAt(null);
        student.setStatus(Status.PENDING);
        usersRepository.save(student);
        return verificationRepository.save(verification);
    }

    @Transactional
    public void deleteVerification(int verificationId, int adminId) {
        requireAdmin(adminId);
        verificationRepository.delete(findVerification(verificationId));
    }

    private Users requireAdmin(int adminId) {
        Users user = usersRepository.findById(adminId)
                .orElseThrow(() -> new NotFoundException("User " + adminId + " not found"));
        if (user.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only admins can review student verifications");
        }
        return user;
    }

    private StudentVerification findVerification(int verificationId) {
        return verificationRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification " + verificationId + " not found"));
    }
}
