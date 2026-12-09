package com.sidequest.Sanchez.admin.controller;

import com.sidequest.Sanchez.admin.dto.CreateReportRequest;
import com.sidequest.Sanchez.admin.dto.ReportDto;
import com.sidequest.Sanchez.admin.entity.ReportStatus;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import com.sidequest.Sanchez.admin.service.ReportService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

	private final ReportService reportService;
	private final AdminSession adminSession;

	// POST /api/reports -> 201 and the new OPEN report. Used by the Report modal and the Dispute button.
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReportDto create(@Valid @RequestBody CreateReportRequest request) {
		return reportService.create(request);
	}

	// GET /api/reports (the OPEN queue), ?status=UNDER_REVIEW / RESOLVED / DISMISSED,
	// and optionally &targetType=ACCEPTANCE for the disputes page.
	// Admin-only, like review, resolve and dismiss below. Anyone logged out or not an admin is refused.
	@GetMapping
	public List<ReportDto> getQueue(
			@RequestParam(defaultValue = "OPEN") ReportStatus status,
			@RequestParam(required = false) ReportTargetType targetType,
			HttpSession session) {
		adminSession.requireAdmin(session);
		return reportService.getQueue(status, targetType);
	}

	// POST /api/reports/{id}/review -> UNDER_REVIEW
	@PostMapping("/{id}/review")
	public ReportDto startReview(@PathVariable Long id, HttpSession session) {
		return reportService.startReview(id, adminSession.requireAdmin(session));
	}

	// POST /api/reports/{id}/resolve -> RESOLVED (the report was valid and handled)
	@PostMapping("/{id}/resolve")
	public ReportDto resolve(@PathVariable Long id, HttpSession session) {
		return reportService.resolve(id, adminSession.requireAdmin(session));
	}

	// POST /api/reports/{id}/dismiss -> DISMISSED (not a real problem)
	@PostMapping("/{id}/dismiss")
	public ReportDto dismiss(@PathVariable Long id, HttpSession session) {
		return reportService.dismiss(id, adminSession.requireAdmin(session));
	}
}
