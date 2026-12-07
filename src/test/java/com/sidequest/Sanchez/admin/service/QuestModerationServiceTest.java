package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.entity.UserEnums.QuestSize;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// The energy refund when an admin rejects a quest: the same 1, 2 or 3 that posting it cost.
class QuestModerationServiceTest {

	@Test
	void refundMatchesThePostingCost() {
		assertEquals(1, QuestModerationService.postingCost(QuestSize.SMALL));
		assertEquals(2, QuestModerationService.postingCost(QuestSize.MEDIUM));
		assertEquals(3, QuestModerationService.postingCost(QuestSize.LARGE));
	}
}
