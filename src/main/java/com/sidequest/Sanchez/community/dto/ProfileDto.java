package com.sidequest.Sanchez.community.dto;

import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;

import java.util.List;

// Everything the Profile & Guild Rank page needs, in one response.
// Public info only: no email, student ID or password hash.
public record ProfileDto(
		Integer userId,
		String fullName,
		Role role,
		Status accountStatus,    // ACTIVE, or SUSPENDED / BANNED so the page can show a notice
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
