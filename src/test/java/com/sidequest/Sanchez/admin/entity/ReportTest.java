package com.sidequest.Sanchez.admin.entity;

import com.sidequest.Daugdaug.account.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// How a report moves through the admin's queue: OPEN -> UNDER_REVIEW -> RESOLVED or DISMISSED.
class ReportTest {

	private final User admin = new User();

	@Test
	void newReportStartsOpen() {
		Report report = new Report();

		assertEquals(ReportStatus.OPEN, report.getStatus());
		assertFalse(report.isClosed());
		assertNull(report.getResolvedBy());
	}

	@Test
	void startingAReviewKeepsItOpenForADecision() {
		Report report = new Report();

		report.startReview();

		assertEquals(ReportStatus.UNDER_REVIEW, report.getStatus());
		assertFalse(report.isClosed());
	}

	@Test
	void resolvingClosesItAndRecordsTheAdmin() {
		Report report = new Report();

		report.resolve(admin);

		assertEquals(ReportStatus.RESOLVED, report.getStatus());
		assertTrue(report.isClosed());
		assertSame(admin, report.getResolvedBy());
	}

	@Test
	void dismissingClosesItAndRecordsTheAdmin() {
		Report report = new Report();

		report.dismiss(admin);

		assertEquals(ReportStatus.DISMISSED, report.getStatus());
		assertTrue(report.isClosed());
		assertSame(admin, report.getResolvedBy());
	}
}
