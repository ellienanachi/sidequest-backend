package com.sidequest.Sanchez.community.controller;

import com.sidequest.Sanchez.community.dto.RankProgressDto;
import com.sidequest.Sanchez.community.service.GuildRankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Guild Rank (Objective 5, Module 3): just the rank, for a badge or progress bar outside the profile page.
// Points are only ever added by the server (completed quests, good reviews), never by a request,
// so there's no endpoint that awards points.
@RestController
@RequestMapping("/api/guild-ranks")
@RequiredArgsConstructor
public class GuildRankController {

	private final GuildRankService guildRankService;

	// GET /api/guild-ranks/1 -> Juan: Squire, 95 points, 65 to Knight. Unknown id -> 404.
	@GetMapping("/{userId}")
	public RankProgressDto getRank(@PathVariable Integer userId) {
		return guildRankService.getProgress(userId);
	}
}
