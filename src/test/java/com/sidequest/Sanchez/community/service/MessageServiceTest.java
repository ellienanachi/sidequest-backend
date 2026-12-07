package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Who is in a quest's chat, and when it closes.
class MessageServiceTest {

	// User 1 posted the quest; user 2's request was accepted.
	private final Quest quest = questPostedBy(1);
	private final QuestAcceptance chat = acceptance(10, 2, "accepted");

	@Test
	void questGiverAndAdventurerAreInTheChat() {
		assertTrue(MessageService.isInChat(chat, quest, 1));
		assertTrue(MessageService.isInChat(chat, quest, 2));
	}

	@Test
	void someoneElseIsNotInTheChat() {
		assertFalse(MessageService.isInChat(chat, quest, 3));
	}

	@Test
	void theNewestAcceptedAdventurerOwnsTheChat() {
		// Student 2 was accepted and cancelled, then student 3 was accepted: the chat is now with student 3.
		QuestAcceptance cancelled = acceptance(10, 2, "cancelled");
		QuestAcceptance replacement = acceptance(11, 3, "accepted");
		QuestAcceptance current = MessageService.currentAcceptance(List.of(cancelled, replacement)).orElseThrow();
		assertEquals(11, current.getId());
		assertFalse(MessageService.isInChat(current, quest, 2));
	}

	@Test
	void requestsThatWereNotAcceptedHaveNoChat() {
		// Student 4 only requested and student 5 was rejected: neither opens a chat.
		QuestAcceptance requested = acceptance(12, 4, "requested");
		QuestAcceptance rejected = acceptance(13, 5, "rejected");
		assertTrue(MessageService.currentAcceptance(List.of(requested, rejected)).isEmpty());
		assertEquals(10, MessageService.currentAcceptance(List.of(chat, requested)).orElseThrow().getId());
	}

	@Test
	void noAcceptanceMeansNoChat() {
		assertTrue(MessageService.currentAcceptance(List.of()).isEmpty());
	}

	@Test
	void cancelledChatsAreReadOnly() {
		assertTrue(MessageService.isClosed("cancelled"));
		assertFalse(MessageService.isClosed("accepted"));
		assertFalse(MessageService.isClosed("in_progress"));
		assertFalse(MessageService.isClosed("completed"));
	}

	private static Quest questPostedBy(int giverId) {
		Users giver = new Users();
		giver.setId(giverId);
		Quest quest = new Quest();
		quest.setPoster(giver);
		return quest;
	}

	private static QuestAcceptance acceptance(int id, int adventurerId, String status) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setId(id);
		acceptance.setAdventurerId(adventurerId);
		acceptance.setStatus(status);
		return acceptance;
	}
}
