package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.Sanchez.community.dto.RankProgressDto;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

// Runs GuildRankService against the sample data (H2, DevDataSeeder).
// @Transactional rolls every test back, so the points never carry over to the next test.
@SpringBootTest
@Transactional
class GuildRankServiceDataTest {

	private static final int JUAN = 1; // 95 points: Squire (80), next is Knight (160)

	@Autowired
	private GuildRankService guildRankService;

	@Autowired
	private QuestAcceptanceRepository acceptanceRepository;

	@Autowired
	private UsersRepository userRepository;

	@Test
	void juanStartsAsASquire() {
		RankProgressDto rank = guildRankService.getProgress(JUAN);
		assertEquals("Squire", rank.title());
		assertEquals(95, rank.points());
		assertEquals(65, rank.pointsToNext());
	}

	@Test
	void completedQuestGivesTheAdventurerTenPoints() {
		RankProgressDto rank = guildRankService.awardCompletion(juansCompletedQuest().getId());
		assertEquals(105, rank.points());
		assertEquals(105, guildRankService.getProgress(JUAN).points());
	}

	@Test
	void questStillInProgressGivesNothing() {
		QuestAcceptance inProgress = acceptanceRepository.findAll().stream()
				.filter(a -> "in_progress".equals(a.getStatus()))
				.findFirst().orElseThrow();
		assertThrows(BadRequestException.class, () -> guildRankService.awardCompletion(inProgress.getId()));
	}

	@Test
	void goodReviewGivesFivePointsAndABadOneNothing() {
		Users juan = userRepository.findById(JUAN).orElseThrow();
		assertEquals(5, guildRankService.awardForReview(juan, 4));
		assertEquals(0, guildRankService.awardForReview(juan, 3));
		assertEquals(100, guildRankService.getProgress(JUAN).points());
	}

	@Test
	void enoughPointsMoveTheTitleUp() {
		// 95 + 7 completed quests x 10 = 165, past Knight (160).
		int acceptanceId = juansCompletedQuest().getId();
		RankProgressDto rank = null;
		for (int i = 0; i < 7; i++) {
			rank = guildRankService.awardCompletion(acceptanceId);
		}
		assertEquals("Knight", rank.title());
	}

	@Test
	void unknownUserOrAcceptanceGives404() {
		assertThrows(NotFoundException.class, () -> guildRankService.getProgress(9999));
		assertThrows(NotFoundException.class, () -> guildRankService.awardCompletion(9999));
	}

	private QuestAcceptance juansCompletedQuest() {
		return acceptanceRepository.findAll().stream()
				.filter(a -> "completed".equals(a.getStatus()) && a.getAdventurerId() == JUAN)
				.findFirst().orElseThrow();
	}
}
