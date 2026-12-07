package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Sanchez.community.dto.ReviewDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Checks the average star rating shown on a profile.
class PublicProfileServiceTest {

	@Test
	void averageIsRoundedToOneDecimal() {
		assertEquals(4.3, PublicProfileService.averageRating(List.of(review(5), review(4), review(4))));
		assertEquals(4.0, PublicProfileService.averageRating(List.of(review(5), review(4), review(3))));
	}

	@Test
	void noReviewsMeansNoAverage() {
		assertNull(PublicProfileService.averageRating(List.of()));
	}

	@Test
	void onlyPendingAccountsAreUnverified() {
		assertFalse(PublicProfileService.isVerified(Status.PENDING));
		assertTrue(PublicProfileService.isVerified(Status.ACTIVE));
		assertTrue(PublicProfileService.isVerified(Status.SUSPENDED));
		assertTrue(PublicProfileService.isVerified(Status.BANNED));
	}

	private static ReviewDto review(int rating) {
		return new ReviewDto(1L, rating, null, 2, "Someone", 3, "Some quest", null);
	}
}
