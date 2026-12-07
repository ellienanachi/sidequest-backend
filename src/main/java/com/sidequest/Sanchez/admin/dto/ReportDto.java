package com.sidequest.Sanchez.admin.dto;

import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportStatus;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;

import java.time.LocalDateTime;

// One report as the admin sees it. The reporter's real name is shown because only admins
// read the queue; students only see aliases.
public record ReportDto(
		Long id,
		Integer reporterId,
		String reporterName,
		ReportTargetType targetType,
		Integer targetId,
		String reason,
		ReportStatus status,
		Integer resolvedById, // null until RESOLVED or DISMISSED
		LocalDateTime createdAt
) {
	// Call inside a transaction: reporter and resolvedBy are lazy.
	public static ReportDto from(Report report) {
		return new ReportDto(
				report.getId(),
				report.getReporter().getId(),
				report.getReporter().getFullName(),
				report.getTargetType(),
				report.getTargetId(),
				report.getReason(),
				report.getStatus(),
				report.getResolvedBy() == null ? null : report.getResolvedBy().getId(),
				report.getCreatedAt());
	}
}
