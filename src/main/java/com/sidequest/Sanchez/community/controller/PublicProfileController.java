package com.sidequest.Sanchez.community.controller;

import com.sidequest.Sanchez.community.dto.ProfileDto;
import com.sidequest.Sanchez.community.service.PublicProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Profile & Guild Rank page (Objective 5): the PUBLIC view of a student, with rank and reviews.
// Public, no login needed. Hynes's ProfileController (Objective 1) owns GET /api/profiles/{userId}
// for the logged-in user's own profile, so this one is at /api/profiles/{userId}/public.
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class PublicProfileController {

	private final PublicProfileService profileService;

	// GET /api/profiles/1/public -> Juan's profile, rank and reviews. Unknown id -> 404.
	@GetMapping("/{userId}/public")
	public ProfileDto getProfile(@PathVariable Integer userId) {
		return profileService.getProfile(userId);
	}
}
