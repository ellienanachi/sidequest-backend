package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.Sanchez.community.dto.RankProgressDto;
import com.sidequest.Sanchez.community.entity.GuildRank;
import com.sidequest.Sanchez.community.repository.GuildRankRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Guild Rank (workbook, Objective 5 Module 3): every way a student earns rank points,
// and how far they are from the next rank. The point values live in GuildRankRules.
@Service
@RequiredArgsConstructor
public class GuildRankService {

	private final GuildRankRepository guildRankRepository;
	private final UsersRepository userRepository;
	private final QuestAcceptanceRepository acceptanceRepository;

	// Module 3, Transaction 1: "rank points ... for completed quests".
	// +10 to the adventurer once the quest giver confirms the quest is done.
	// Objective 4's complete step can call this once, right after it marks the acceptance "completed".
	@Transactional
	public RankProgressDto awardCompletion(Integer acceptanceId) {
		QuestAcceptance acceptance = acceptanceRepository.findById(acceptanceId)
				.orElseThrow(() -> new NotFoundException("Acceptance " + acceptanceId + " not found"));
		checkCompleted(acceptance);
		Users adventurer = userRepository.findById(acceptance.getAdventurerId())
				.orElseThrow(() -> new NotFoundException("User " + acceptance.getAdventurerId() + " not found"));
		return award(adventurer, GuildRankRules.COMPLETED_QUEST_POINTS);
	}

	// Module 3, Transaction 1: "... and good ratings". +5 for a 4 or 5 star review, 0 otherwise.
	// Called by ReviewService in the same transaction as saving the review.
	// Returns the points given, so the caller can tell whether the rank changed.
	@Transactional
	public int awardForReview(Users reviewee, int rating) {
		int points = GuildRankRules.pointsForReview(rating);
		if (points > 0) {
			award(reviewee, points);
		}
		return points;
	}

	// Module 3, Transaction 2: the rank shown on the profile. Title, level ("3 of 6"),
	// the next rank, points still needed and the progress bar's percent.
	@Transactional(readOnly = true)
	public RankProgressDto getProgress(Integer userId) {
		if (!userRepository.existsById(userId)) {
			throw new NotFoundException("User " + userId + " not found");
		}
		int points = guildRankRepository.findByUserId(userId).map(GuildRank::getRankPoints).orElse(0);
		return RankProgressDto.of(points);
	}

	// Only a finished quest earns points: not one that's still in progress, disputed or cancelled.
	static void checkCompleted(QuestAcceptance acceptance) {
		if (!"completed".equals(acceptance.getStatus())) {
			throw new BadRequestException("Rank points are only given for a completed quest");
		}
	}

	// Adds the points; GuildRank.addPoints moves the title up if a new rank was reached.
	private RankProgressDto award(Users user, int points) {
		GuildRank rank = guildRankRepository.findByUserId(user.getId()).orElseGet(() -> {
			GuildRank newRank = new GuildRank(); // every user should have one, but just in case
			newRank.setUser(user);
			return newRank;
		});
		rank.addPoints(points);
		guildRankRepository.save(rank);
		return RankProgressDto.of(rank.getRankPoints());
	}
}
