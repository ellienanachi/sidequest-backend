package com.sidequest.DelaCruz.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// The quest's own status follows the person doing it, and only open quests can be requested.
class QuestAcceptanceServiceTest {

	private final QuestAcceptanceRepository acceptances = mock(QuestAcceptanceRepository.class);
	private final QuestRepository quests = mock(QuestRepository.class);
	private final QuestAcceptanceService service =
			new QuestAcceptanceService(acceptances, mock(NotificationService.class), quests);

	// Quest 9, posted by user 1. User 2 is the adventurer.
	private Quest quest;

	@BeforeEach
	void setUp() {
		Users giver = new Users();
		giver.setId(1);
		quest = new Quest();
		quest.setPoster(giver);
		quest.setStatus(QuestStatus.OPEN);
		when(quests.findById(9)).thenReturn(Optional.of(quest));
		when(acceptances.save(any())).thenAnswer(call -> call.getArgument(0));
	}

	@Test
	void acceptingSomeoneTakesTheQuestOffTheBoard() {
		withAcceptance("requested");
		service.changeStatus(5, "accepted");
		assertEquals(QuestStatus.ACCEPTED, quest.getStatus());
	}

	@Test
	void finishingItCompletesTheQuest() {
		quest.setStatus(QuestStatus.ACCEPTED);
		withAcceptance("in_progress");
		service.changeStatus(5, "completed");
		assertEquals(QuestStatus.COMPLETED, quest.getStatus());
	}

	@Test
	void droppingOutPutsTheQuestBackOnTheBoard() {
		quest.setStatus(QuestStatus.ACCEPTED);
		withAcceptance("accepted");
		service.changeStatus(5, "cancelled");
		assertEquals(QuestStatus.OPEN, quest.getStatus());
	}

	@Test
	void withdrawingARequestLeavesTheQuestAlone() {
		withAcceptance("requested");
		service.changeStatus(5, "cancelled");
		assertEquals(QuestStatus.OPEN, quest.getStatus());
		verify(quests, never()).save(any());
	}

	@Test
	void youCannotRequestYourOwnQuest() {
		assertThrows(ResponseStatusException.class, () -> service.request(requestBy(1)));
	}

	@Test
	void youCannotRequestAQuestThatIsNotOpen() {
		quest.setStatus(QuestStatus.PENDING);
		assertThrows(ResponseStatusException.class, () -> service.request(requestBy(2)));
	}

	@Test
	void anOpenQuestCanBeRequested() {
		assertEquals("requested", service.request(requestBy(2)).getStatus());
	}

	private void withAcceptance(String status) {
		QuestAcceptance acceptance = requestBy(2);
		acceptance.setId(5);
		acceptance.setStatus(status);
		when(acceptances.findById(5)).thenReturn(Optional.of(acceptance));
	}

	private static QuestAcceptance requestBy(int adventurerId) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setQuestId(9);
		acceptance.setAdventurerId(adventurerId);
		return acceptance;
	}
}
