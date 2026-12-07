package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Who can open a dispute about an accepted quest: only the two people in it.
class ReportServiceTest {

	// User 1 posted the quest, user 2 is the adventurer.
	private final Quest quest = questPostedBy(1);
	private final QuestAcceptance acceptance = acceptanceBy(2);

	@Test
	void questGiverCanDispute() {
		assertTrue(ReportService.isPartOf(acceptance, quest, 1));
	}

	@Test
	void adventurerCanDispute() {
		assertTrue(ReportService.isPartOf(acceptance, quest, 2));
	}

	@Test
	void someoneOutsideTheQuestCannotDispute() {
		assertFalse(ReportService.isPartOf(acceptance, quest, 3));
	}

	private static Quest questPostedBy(int giverId) {
		Users giver = new Users();
		giver.setId(giverId);
		Quest quest = new Quest();
		quest.setPoster(giver);
		return quest;
	}

	private static QuestAcceptance acceptanceBy(int adventurerId) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setAdventurerId(adventurerId);
		return acceptance;
	}
}
