package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.Sanchez.community.dto.CreateReviewRequest;
import com.sidequest.Sanchez.community.dto.ReviewDto;
import com.sidequest.Sanchez.community.entity.Review;
import com.sidequest.Sanchez.community.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Rate and review after a completed quest (Objective 5, Community Engagement).
@Service
@RequiredArgsConstructor
public class ReviewService {

	private final ReviewRepository reviewRepository;
	private final QuestAcceptanceRepository acceptanceRepository;
	private final QuestRepository questRepository;
	private final UsersRepository userRepository;
	private final GuildRankService guildRankService;

	// One transaction: the review and the rank points are saved together, or neither is.
	@Transactional
	public ReviewDto createReview(CreateReviewRequest request) {
		QuestAcceptance acceptance = acceptanceRepository.findById(request.acceptanceId())
				.orElseThrow(() -> new NotFoundException("Acceptance " + request.acceptanceId() + " not found"));
		Users reviewer = userRepository.findById(request.reviewerId())
				.orElseThrow(() -> new NotFoundException("User " + request.reviewerId() + " not found"));

		// Rule 0: suspended or banned accounts can't write reviews.
		if (reviewer.getStatus() != Status.ACTIVE) {
			throw new BadRequestException("Only active accounts can write reviews");
		}

		// Rule 1: only finished quests can be reviewed.
		if (!"completed".equals(acceptance.getStatus())) {
			throw new BadRequestException("You can only review a completed quest");
		}

		// Rule 2: only the quest giver and the adventurer can review, and each reviews the other.
		Quest quest = questRepository.findById(acceptance.getQuestId())
				.orElseThrow(() -> new NotFoundException("Quest " + acceptance.getQuestId() + " not found"));
		Integer revieweeId = otherSide(acceptance, quest, reviewer.getId());
		if (revieweeId == null) {
			throw new BadRequestException("Only the quest giver and the adventurer can review this quest");
		}
		Users reviewee = userRepository.findById(revieweeId)
				.orElseThrow(() -> new NotFoundException("User " + revieweeId + " not found"));

		// Rule 3: one review each per quest. The database's unique constraint is the backup.
		if (reviewRepository.existsByAcceptanceIdAndReviewerId(acceptance.getId(), reviewer.getId())) {
			throw new ConflictException("You already reviewed this quest");
		}

		Review review = new Review();
		review.setAcceptance(acceptance);
		review.setReviewer(reviewer);
		review.setRating(request.rating());
		review.setComment(request.comment());
		reviewRepository.save(review);

		// +5 rank points for a 4 or 5 star review, to the person reviewed (GuildRankService).
		guildRankService.awardForReview(reviewee, request.rating());

		return ReviewDto.from(review, quest);
	}

	// The person being reviewed: the adventurer if the quest giver is reviewing, and the other way round.
	// Null if the reviewer wasn't part of this quest.
	// Riley's QuestAcceptance stores plain ids, so this returns the other person's id.
	static Integer otherSide(QuestAcceptance acceptance, Quest quest, int reviewerId) {
		int giverId = quest.getPoster().getId();
		int adventurerId = acceptance.getAdventurerId();
		if (giverId == reviewerId) {
			return adventurerId;
		}
		if (adventurerId == reviewerId) {
			return giverId;
		}
		return null;
	}
}
