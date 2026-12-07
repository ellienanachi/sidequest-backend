package com.sidequest.Sanchez.admin.entity;

import com.sidequest.Daugdaug.entity.Users;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// A complaint about a quest or a user, or a dispute about an accepted quest.
@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
public class Report {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "reporter_id", nullable = false)
	private Users reporter;

	@Enumerated(EnumType.STRING)
	@Column(name = "target_type", nullable = false, length = 20)
	private ReportTargetType targetType;

	// Plain id (no FK) because it can point at a quest, a user or an acceptance.
	@Column(name = "target_id", nullable = false)
	private Integer targetId;

	@Column(nullable = false, length = 1000)
	private String reason;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ReportStatus status = ReportStatus.OPEN;

	// The admin who handled it. Null until resolved.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resolved_by")
	private Users resolvedBy;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	// RESOLVED (action taken) and DISMISSED (not a real problem) are final.
	public boolean isClosed() {
		return status == ReportStatus.RESOLVED || status == ReportStatus.DISMISSED;
	}

	// An admin opened it: it leaves the OPEN queue but isn't decided yet.
	public void startReview() {
		status = ReportStatus.UNDER_REVIEW;
	}

	// The report was valid and the admin handled it.
	public void resolve(Users admin) {
		close(ReportStatus.RESOLVED, admin);
	}

	// The report wasn't a real problem.
	public void dismiss(Users admin) {
		close(ReportStatus.DISMISSED, admin);
	}

	private void close(ReportStatus finalStatus, Users admin) {
		status = finalStatus;
		resolvedBy = admin;
	}
}
