package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.account.entity.Profile;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.repository.ProfileRepository;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.Sanchez.community.dto.ProfileDto;
import com.sidequest.Sanchez.community.dto.RankProgressDto;
import com.sidequest.Sanchez.community.dto.ReviewDto;
import com.sidequest.Sanchez.community.entity.GuildRank;
import com.sidequest.Sanchez.community.repository.GuildRankRepository;
import com.sidequest.Sanchez.community.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Builds a student's public profile from four tables: users, profiles, guild_ranks and reviews.
@Service
@RequiredArgsConstructor
public class ProfileService {

	private final UserRepository userRepository;
	private final ProfileRepository profileRepository;
	private final GuildRankRepository guildRankRepository;
	private final ReviewRepository reviewRepository;

	// readOnly: this only reads, so Hibernate can skip checking for changes.
	@Transactional(readOnly = true)
	public ProfileDto getProfile(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

		// Every seeded user has both, but don't crash if one is missing.
		Profile profile = profileRepository.findByUserId(userId).orElse(null);
		int points = guildRankRepository.findByUserId(userId).map(GuildRank::getRankPoints).orElse(0);

		List<ReviewDto> reviews = reviewRepository.findReceivedBy(userId).stream()
				.map(ReviewDto::from)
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
				RankProgressDto.of(points),
				averageRating(reviews),
				reviews.size(),
				reviews);
	}

	// An account only leaves PENDING when an admin approves the student ID, so every other status
	// was verified once. A suspended or banned student is still a real CIT-U student.
	static boolean isVerified(UserStatus status) {
		return status != UserStatus.PENDING;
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
