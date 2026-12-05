package com.sidequest.Sanchez.community.service;

import com.sidequest.DelaCruz.transaction.entity.AcceptanceStatus;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import com.sidequest.common.web.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Only a finished quest earns rank points.
class GuildRankServiceTest {

	@Test
	void completedQuestEarnsPoints() {
		assertDoesNotThrow(() -> GuildRankService.checkCompleted(acceptance(AcceptanceStatus.COMPLETED)));
	}

	@Test
	void unfinishedQuestEarnsNothing() {
		for (AcceptanceStatus status : new AcceptanceStatus[] {
				AcceptanceStatus.ACCEPTED, AcceptanceStatus.FUNDED, AcceptanceStatus.DONE,
				AcceptanceStatus.DISPUTED, AcceptanceStatus.CANCELLED, AcceptanceStatus.REFUNDED}) {
			assertThrows(BadRequestException.class, () -> GuildRankService.checkCompleted(acceptance(status)),
					status + " should not earn points");
		}
	}

	private static QuestAcceptance acceptance(AcceptanceStatus status) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setStatus(status);
		return acceptance;
	}
}
