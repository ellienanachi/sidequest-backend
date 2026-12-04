package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.DelaCruz.transaction.entity.AcceptanceStatus;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Who is in a quest's chat, and when it closes.
class MessageServiceTest {

	private final User giver = user(1L);
	private final QuestAcceptance chat = acceptance(10L, giver, user(2L));

	@Test
	void questGiverAndAdventurerAreInTheChat() {
		assertTrue(MessageService.isInChat(chat, 1L));
		assertTrue(MessageService.isInChat(chat, 2L));
	}

	@Test
	void someoneElseIsNotInTheChat() {
		assertFalse(MessageService.isInChat(chat, 3L));
	}

	@Test
	void theNewestAcceptanceOwnsTheChat() {
		// Student 2 accepted first and cancelled, then student 3 accepted: the chat is now with student 3.
		QuestAcceptance replacement = acceptance(11L, giver, user(3L));
		QuestAcceptance current = MessageService.currentAcceptance(List.of(chat, replacement)).orElseThrow();

		assertEquals(11L, current.getId());
		assertFalse(MessageService.isInChat(current, 2L));
	}

	@Test
	void noAcceptanceMeansNoChat() {
		assertTrue(MessageService.currentAcceptance(List.of()).isEmpty());
	}

	@Test
	void cancelledOrRefundedChatsAreReadOnly() {
		assertTrue(MessageService.isClosed(AcceptanceStatus.CANCELLED));
		assertTrue(MessageService.isClosed(AcceptanceStatus.REFUNDED));
		assertFalse(MessageService.isClosed(AcceptanceStatus.FUNDED));
		assertFalse(MessageService.isClosed(AcceptanceStatus.COMPLETED));
		assertFalse(MessageService.isClosed(AcceptanceStatus.DISPUTED));
	}

	private static User user(Long id) {
		User user = new User();
		user.setId(id);
		return user;
	}

	private static QuestAcceptance acceptance(Long id, User giver, User adventurer) {
		Quest quest = new Quest();
		quest.setPoster(giver);
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setId(id);
		acceptance.setQuest(quest);
		acceptance.setAdventurer(adventurer);
		return acceptance;
	}
}
