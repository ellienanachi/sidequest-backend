package com.sidequest.Sanchez.community.service;

import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.common.web.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Only a finished quest earns rank points.
class GuildRankServiceTest {

	@Test
	void completedQuestEarnsPoints() {
		assertDoesNotThrow(() -> GuildRankService.checkCompleted(acceptance("completed")));
	}

	@Test
	void unfinishedQuestEarnsNothing() {
		// Riley's other statuses (QuestAcceptanceService.TRANSITIONS).
		for (String status : new String[] {"requested", "accepted", "in_progress", "rejected", "cancelled"}) {
			assertThrows(BadRequestException.class, () -> GuildRankService.checkCompleted(acceptance(status)),
					status + " should not earn points");
		}
	}

	private static QuestAcceptance acceptance(String status) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setStatus(status);
		return acceptance;
	}
}
