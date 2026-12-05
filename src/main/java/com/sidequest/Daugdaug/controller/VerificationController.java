package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.entity.StudentVerification;
import com.sidequest.Daugdaug.service.VerificationService;
import com.sidequest.common.web.BadRequestException;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/verifications")
@AllArgsConstructor
public class VerificationController {
    private final VerificationService verificationService;

    public record ResubmitRequest(String photoUrl) { }
    public record ReviewResponse(int id, String status, LocalDateTime reviewedAt) {
        static ReviewResponse from(StudentVerification verification) {
            return new ReviewResponse(verification.getId(), verification.getStatus().name(), verification.getReviewedAt());
        }
    }
    public record QueueItem(int id, int userId, String photoUrl, String status, LocalDateTime submittedAt) {
        static QueueItem from(StudentVerification verification) {
            return new QueueItem(verification.getId(), verification.getUsers().getId(),
                    verification.getIdPhotoUrl(), verification.getStatus().name(), verification.getSubmittedAt());
        }
    }

    @GetMapping
    public List<QueueItem> list(HttpSession session) {
        int adminId = requireLogin(session);
        return verificationService.listVerifications(adminId).stream().map(QueueItem::from).toList();
    }

    @GetMapping("/{verificationId}")
    public QueueItem get(@PathVariable int verificationId, HttpSession session) {
        int adminId = requireLogin(session);
        return QueueItem.from(verificationService.getVerification(verificationId, adminId));
    }

    @PostMapping("/{verificationId}/approve")
    public ReviewResponse approve(@PathVariable int verificationId, HttpSession session) {
        return ReviewResponse.from(verificationService.approve(verificationId, requireLogin(session)));
    }

    @PostMapping("/{verificationId}/reject")
    public ReviewResponse reject(@PathVariable int verificationId, HttpSession session) {
        return ReviewResponse.from(verificationService.reject(verificationId, requireLogin(session)));
    }

    @PostMapping("/users/{userId}/resubmit")
    public ReviewResponse resubmit(@PathVariable int userId, @RequestBody ResubmitRequest request, HttpSession session) {
        if (requireLogin(session) != userId) {
            throw new BadRequestException("Only the student can resubmit their ID");
        }
        return ReviewResponse.from(verificationService.resubmit(userId, request.photoUrl()));
    }

    @DeleteMapping("/{verificationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int verificationId, HttpSession session) {
        verificationService.deleteVerification(verificationId, requireLogin(session));
    }

    private int requireLogin(HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            throw new BadRequestException("Login is required");
        }
        return (Integer) session.getAttribute("userId");
    }
}
