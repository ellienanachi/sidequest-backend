package com.sidequest.Daugdaug.entity;

import com.sidequest.Daugdaug.entity.VerificationEnums.VerificationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table (name = "student_verifications")
public class StudentVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn (name = "user_id", nullable = false)
    private Users users;

    private String idPhotoUrl;

    @Enumerated(EnumType.STRING)
    private VerificationStatus status = VerificationStatus.PENDING;

    @ManyToOne
    @JoinColumn(name = "reviewed_by", nullable = true)
    private Users reviewedBy;

    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
}
