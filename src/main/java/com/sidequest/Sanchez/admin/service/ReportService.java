package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.Sanchez.admin.dto.CreateReportRequest;
import com.sidequest.Sanchez.admin.dto.ReportDto;
import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportStatus;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import com.sidequest.Sanchez.admin.repository.ReportRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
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
	private final UsersRepository userRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;

	@Transactional
	public ReportDto create(CreateReportRequest request) {
		Users reporter = findUser(request.reporterId());

		// Rule 1: only verified, active accounts can report (not PENDING, SUSPENDED or BANNED).
		if (reporter.getStatus() != Status.ACTIVE) {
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
	public ReportDto startReview(Long reportId, Integer adminId) {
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
	public ReportDto resolve(Long reportId, Integer adminId) {
		Report report = findNotClosed(reportId);
		report.resolve(findAdmin(adminId));
		return ReportDto.from(report);
	}

	// OPEN or UNDER_REVIEW -> DISMISSED
	@Transactional
	public ReportDto dismiss(Long reportId, Integer adminId) {
		Report report = findNotClosed(reportId);
		report.dismiss(findAdmin(adminId));
		return ReportDto.from(report);
	}

	private void checkTarget(Users reporter, ReportTargetType targetType, Integer targetId) {
		switch (targetType) {
			case USER -> {
				findUser(targetId);
				if (targetId == reporter.getId()) {
					throw new BadRequestException("You can't report yourself");
				}
			}
			case QUEST -> {
				Quest quest = findQuest(targetId);
				if (quest.getPoster().getId() == reporter.getId()) {
					throw new BadRequestException("You can't report your own quest");
				}
			}
			case ACCEPTANCE -> {
				QuestAcceptance acceptance = acceptanceRepository.findById(targetId)
						.orElseThrow(() -> new NotFoundException("Acceptance " + targetId + " not found"));
				Quest quest = findQuest(acceptance.getQuestId());
				if (!isPartOf(acceptance, quest, reporter.getId())) {
					throw new BadRequestException("Only the quest giver and the adventurer can open a dispute");
				}
			}
		}
	}

	// A dispute is between the two people in the quest: the quest giver and the adventurer.
	// Riley's QuestAcceptance stores plain ids, so the quest (for its poster) is passed in.
	static boolean isPartOf(QuestAcceptance acceptance, Quest quest, int userId) {
		return acceptance.getAdventurerId() == userId
				|| quest.getPoster().getId() == userId;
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
	private Users findAdmin(Integer adminId) {
		Users admin = findUser(adminId);
		if (admin.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only an admin can handle a report");
		}
		return admin;
	}

	private Report findReport(Long reportId) {
		return reportRepository.findById(reportId)
				.orElseThrow(() -> new NotFoundException("Report " + reportId + " not found"));
	}

	private Quest findQuest(Integer questId) {
		return questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
	}

	private Users findUser(Integer userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}

	// UNDER_REVIEW -> "under review"
	private static String label(ReportStatus status) {
		return status.name().toLowerCase().replace('_', ' ');
	}
}
