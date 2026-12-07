package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Checks who gets reviewed: always the other side of the quest.
class ReviewServiceTest {

	// User 1 posted the quest, user 2 is the adventurer.
	private final Quest quest = questPostedBy(1);
	private final QuestAcceptance acceptance = acceptanceBy(2);

	@Test
	void questGiverReviewsTheAdventurer() {
		assertEquals(2, ReviewService.otherSide(acceptance, quest, 1));
	}

	@Test
	void adventurerReviewsTheQuestGiver() {
		assertEquals(1, ReviewService.otherSide(acceptance, quest, 2));
	}

	@Test
	void someoneOutsideTheQuestCannotReview() {
		assertNull(ReviewService.otherSide(acceptance, quest, 3));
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
