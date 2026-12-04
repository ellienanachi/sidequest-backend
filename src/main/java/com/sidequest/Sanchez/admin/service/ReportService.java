package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.Sanchez.admin.dto.CreateReportRequest;
import com.sidequest.Sanchez.admin.dto.ReportDto;
import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportStatus;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import com.sidequest.Sanchez.admin.repository.ReportRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.Daugdaug.quest.repository.QuestRepository;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import com.sidequest.DelaCruz.transaction.repository.QuestAcceptanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Reports and disputes (Objective 5, Admin Moderation).
// A student reports a quest or a user; the quest giver or the adventurer can open a dispute
// about their accepted quest (target ACCEPTANCE). Admins work through the queue.
@Service
@RequiredArgsConstructor
public class ReportService {

	// Statuses that still count as "being looked at", so the same person can't report the same thing again.
	private static final List<ReportStatus> NOT_CLOSED = List.of(ReportStatus.OPEN, ReportStatus.UNDER_REVIEW);

	private final ReportRepository reportRepository;
	private final UserRepository userRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;

	@Transactional
	public ReportDto create(CreateReportRequest request) {
		User reporter = findUser(request.reporterId());

		// Rule 1: only verified, active accounts can report (not PENDING, SUSPENDED or BANNED).
		if (reporter.getStatus() != UserStatus.ACTIVE) {
			throw new BadRequestException("Only active accounts can send a report");
		}

		// Rule 2: the target must exist, and you can't report yourself or your own quest.
		checkTarget(reporter, request.targetType(), request.targetId());

		// Rule 3: one report at a time per target. After it's closed you can report again.
		if (reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatusIn(
				reporter.getId(), request.targetType(), request.targetId(), NOT_CLOSED)) {
			throw new ConflictException("You already reported this, and an admin is still looking at it");
		}

		Report report = new Report();
		report.setReporter(reporter);
		report.setTargetType(request.targetType());
		report.setTargetId(request.targetId());
		report.setReason(request.reason().trim());
		return ReportDto.from(reportRepository.save(report));
	}

	// The admin's queue (OPEN by default), oldest first. targetType is optional: ACCEPTANCE gives only disputes.
	@Transactional(readOnly = true)
	public List<ReportDto> getQueue(ReportStatus status, ReportTargetType targetType) {
		List<Report> reports = targetType == null
				? reportRepository.findByStatusOrderByCreatedAtAsc(status)
				: reportRepository.findByStatusAndTargetTypeOrderByCreatedAtAsc(status, targetType);
		return reports.stream().map(ReportDto::from).toList();
	}

	// OPEN -> UNDER_REVIEW
	@Transactional
	public ReportDto startReview(Long reportId, Long adminId) {
		Report report = findReport(reportId);
		findAdmin(adminId);
		if (report.getStatus() != ReportStatus.OPEN) {
			throw new ConflictException("This report is already " + label(report.getStatus()));
		}
		report.startReview();
		return ReportDto.from(report); // saved automatically when the transaction ends
	}

	// OPEN or UNDER_REVIEW -> RESOLVED
	// Suspending a user or refunding a dispute are separate admin actions (next steps).
	@Transactional
	public ReportDto resolve(Long reportId, Long adminId) {
		Report report = findNotClosed(reportId);
		report.resolve(findAdmin(adminId));
		return ReportDto.from(report);
	}

	// OPEN or UNDER_REVIEW -> DISMISSED
	@Transactional
	public ReportDto dismiss(Long reportId, Long adminId) {
		Report report = findNotClosed(reportId);
		report.dismiss(findAdmin(adminId));
		return ReportDto.from(report);
	}

	private void checkTarget(User reporter, ReportTargetType targetType, Long targetId) {
		switch (targetType) {
			case USER -> {
				findUser(targetId);
				if (targetId.equals(reporter.getId())) {
					throw new BadRequestException("You can't report yourself");
				}
			}
			case QUEST -> {
				Quest quest = questRepository.findById(targetId)
						.orElseThrow(() -> new NotFoundException("Quest " + targetId + " not found"));
				if (quest.getPoster().getId().equals(reporter.getId())) {
					throw new BadRequestException("You can't report your own quest");
				}
			}
			case ACCEPTANCE -> {
				QuestAcceptance acceptance = acceptanceRepository.findById(targetId)
						.orElseThrow(() -> new NotFoundException("Acceptance " + targetId + " not found"));
				if (!isPartOf(acceptance, reporter.getId())) {
					throw new BadRequestException("Only the quest giver and the adventurer can open a dispute");
				}
			}
		}
	}

	// A dispute is between the two people in the quest: the quest giver and the adventurer.
	static boolean isPartOf(QuestAcceptance acceptance, Long userId) {
		return acceptance.getAdventurer().getId().equals(userId)
				|| acceptance.getQuest().getPoster().getId().equals(userId);
	}

	// Rule 4: a report is decided once. Resolving or dismissing it again is a conflict.
	private Report findNotClosed(Long reportId) {
		Report report = findReport(reportId);
		if (report.isClosed()) {
			throw new ConflictException("This report is already " + label(report.getStatus()));
		}
		return report;
	}

	// Rule 5: only admins handle reports. Spring Security will enforce this later; for now the service checks it.
	private User findAdmin(Long adminId) {
		User admin = findUser(adminId);
		if (admin.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only an admin can handle a report");
		}
		return admin;
	}

	private Report findReport(Long reportId) {
		return reportRepository.findById(reportId)
				.orElseThrow(() -> new NotFoundException("Report " + reportId + " not found"));
	}

	private User findUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}

	// UNDER_REVIEW -> "under review"
	private static String label(ReportStatus status) {
		return status.name().toLowerCase().replace('_', ' ');
	}
}
