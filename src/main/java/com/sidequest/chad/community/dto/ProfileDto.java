package com.sidequest.chad.community.dto;

import com.sidequest.hynes.account.entity.Role;
import com.sidequest.hynes.account.entity.UserStatus;

import java.util.List;

// Everything the Profile & Guild Rank page needs, in one response.
// Public info only: no email, student ID or password hash.
public record ProfileDto(
		Long userId,
		String fullName,
		Role role,
		UserStatus accountStatus, // ACTIVE, or SUSPENDED / BANNED so the page can show a notice
		boolean verified,         // the "Verified CIT-U student" badge: an admin approved their student ID
		String program,         // e.g. "BSIT", null for the admin
		Integer yearLevel,
		String preferredLocation,
		RankProgressDto rank,
		Double averageRating,    // e.g. 4.0, null when there are no reviews yet
		int reviewCount,
		List<ReviewDto> reviews  // reviews received, newest first
) {
}
