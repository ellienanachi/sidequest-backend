package com.sidequest.Sanchez.admin.repository;

import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportStatus;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

	// The admin's queue, oldest first.
	List<Report> findByStatusOrderByCreatedAtAsc(ReportStatus status);

	// The same queue for one kind of target, e.g. only disputes (ACCEPTANCE).
	List<Report> findByStatusAndTargetTypeOrderByCreatedAtAsc(ReportStatus status, ReportTargetType targetType);

	// Does this person already have a report on this target that isn't closed yet?
	boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatusIn(
			Integer reporterId, ReportTargetType targetType, Integer targetId, Collection<ReportStatus> statuses);
}
