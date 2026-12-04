package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Who can open a dispute about an accepted quest: only the two people in it.
class ReportServiceTest {

	private final QuestAcceptance acceptance = acceptance(user(1L), user(2L));

	@Test
	void questGiverCanDispute() {
		assertTrue(ReportService.isPartOf(acceptance, 1L));
	}

	@Test
	void adventurerCanDispute() {
		assertTrue(ReportService.isPartOf(acceptance, 2L));
	}

	@Test
	void someoneOutsideTheQuestCannotDispute() {
		assertFalse(ReportService.isPartOf(acceptance, 3L));
	}

	private static User user(Long id) {
		User user = new User();
		user.setId(id);
		return user;
	}

	private static QuestAcceptance acceptance(User giver, User adventurer) {
		Quest quest = new Quest();
		quest.setPoster(giver);
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setQuest(quest);
		acceptance.setAdventurer(adventurer);
		return acceptance;
	}
}
