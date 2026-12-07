package com.sidequest.Sanchez.community.repository;

import com.sidequest.Sanchez.community.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	// Reviews someone RECEIVED, newest first.
	// The ERD has no "reviewee" column: the person reviewed is the other side of the acceptance.
	// So: the user was in the quest (the adventurer or the quest giver), and someone else wrote the review.
	// Riley's QuestAcceptance stores the quest as a plain id, so the quest is joined by id.
	// "join fetch" loads the reviewer and the acceptance in the same query.
	@Query("""
			select r from Review r
			join fetch r.reviewer
			join fetch r.acceptance a
			join Quest q on q.id = a.questId
			where r.reviewer.id <> :userId
			  and (a.adventurerId = :userId or q.poster.id = :userId)
			order by r.createdAt desc, r.id desc
			""")
	List<Review> findReceivedBy(@Param("userId") Integer userId);

	// Spring writes this query from the method name: "does a review with this acceptance and reviewer exist?"
	boolean existsByAcceptanceIdAndReviewerId(Integer acceptanceId, Integer reviewerId);
}
