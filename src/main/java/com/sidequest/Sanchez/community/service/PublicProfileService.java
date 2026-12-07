package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Profile;
import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.ProfileRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.Sanchez.community.dto.ProfileDto;
import com.sidequest.Sanchez.community.dto.ReviewDto;
import com.sidequest.Sanchez.community.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Builds a student's public profile from four tables: users, profiles, guild_ranks and reviews.
@Service
@RequiredArgsConstructor
public class PublicProfileService {

	private final UsersRepository userRepository;
	private final ProfileRepository profileRepository;
	private final QuestRepository questRepository;
	private final GuildRankService guildRankService;
	private final ReviewRepository reviewRepository;

	// readOnly: this only reads, so Hibernate can skip checking for changes.
	@Transactional(readOnly = true)
	public ProfileDto getProfile(Integer userId) {
		Users user = userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

		// Every seeded user has both, but don't crash if one is missing.
		Profile profile = profileRepository.findByUsersId(userId).orElse(null);

		// Riley's QuestAcceptance only stores the quest's id, so each review's quest is looked up for its title.
		List<ReviewDto> reviews = reviewRepository.findReceivedBy(userId).stream()
				.map(review -> ReviewDto.from(review, findQuest(review.getAcceptance().getQuestId())))
				.toList();

		return new ProfileDto(
				user.getId(),
				user.getFullName(),
				user.getRole(),
				user.getStatus(),
				isVerified(user.getStatus()),
				profile != null ? profile.getProgram() : null,
				profile != null ? profile.getYearLevel() : null,
				user.getPreferredLocation(),
				guildRankService.getProgress(userId),
				averageRating(reviews),
				reviews.size(),
				reviews);
	}

	// An account only leaves PENDING when an admin approves the student ID, so every other status
	// was verified once. A suspended or banned student is still a real CIT-U student.
	static boolean isVerified(Status status) {
		return status != Status.PENDING;
	}

	private Quest findQuest(int questId) {
		return questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
	}

	// Average stars rounded to 1 decimal, e.g. 4.33 -> 4.3. Null when there are no reviews.
	static Double averageRating(List<ReviewDto> reviews) {
		if (reviews.isEmpty()) {
			return null;
		}
		double average = reviews.stream().mapToInt(ReviewDto::rating).average().orElse(0);
		return Math.round(average * 10) / 10.0;
	}
}
