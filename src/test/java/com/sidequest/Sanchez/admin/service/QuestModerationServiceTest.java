package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.account.entity.Tier;
import com.sidequest.Daugdaug.account.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// The energy refund when an admin rejects a quest: the posting cost comes back, up to the cap.
class QuestModerationServiceTest {

	private final LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);

	@Test
	void refundsTheFullPostingCost() {
		User user = userWith(5, now); // free tier, cap 10

		int refunded = QuestModerationService.refundEnergy(user, 3, now); // a Large quest costs 3

		assertEquals(3, refunded);
		assertEquals(8, user.getEnergy());
	}

	@Test
	void refundStopsAtTheCap() {
		User user = userWith(9, now);

		int refunded = QuestModerationService.refundEnergy(user, 3, now);

		assertEquals(1, refunded);
		assertEquals(10, user.getEnergy());
	}

	@Test
	void guildPassHasAHigherCap() {
		User user = userWith(18, now);
		user.setTier(Tier.GUILD_PASS); // cap 20, no expiry set

		assertEquals(2, QuestModerationService.refundEnergy(user, 3, now));
		assertEquals(20, user.getEnergy());
	}

	@Test
	void countsRecoveryAndKeepsTheTimer() {
		// Stored 4 energy 70 minutes ago: +2 recovered (60 min), 10 minutes toward the next +1.
		User user = userWith(4, now.minusMinutes(70));

		int refunded = QuestModerationService.refundEnergy(user, 2, now);

		assertEquals(2, refunded);
		assertEquals(8, user.getEnergy()); // 4 + 2 recovered + 2 refunded
		assertEquals(now.minusMinutes(10), user.getEnergyUpdatedAt()); // next +1 still comes in 20 minutes
	}

	private static User userWith(int energy, LocalDateTime storedAt) {
		User user = new User(); // FREE tier by default
		user.setEnergy(energy);
		user.setEnergyUpdatedAt(storedAt);
		return user;
	}
}
