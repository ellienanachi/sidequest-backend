package com.sidequest.Sanchez.community.dto;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Sanchez.community.entity.Review;

import java.time.LocalDateTime;

// One review on a profile: who wrote it, for which quest, the stars and the comment.
public record ReviewDto(
		Long id,
		int rating,
		String comment,
		Integer reviewerId,
		String reviewerName,
		Integer questId,
		String questTitle,
		LocalDateTime createdAt
) {

	// Call inside a transaction: the reviewer is lazy.
	// The quest is passed in because Riley's QuestAcceptance only stores its id.
	public static ReviewDto from(Review review, Quest quest) {
		return new ReviewDto(
				review.getId(),
				review.getRating(),
				review.getComment(),
				review.getReviewer().getId(),
				review.getReviewer().getFullName(),
				quest.getId(),
				quest.getTitle(),
				review.getCreatedAt());
	}
}
