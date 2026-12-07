package com.sidequest.Sanchez.admin.dto;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.entity.UserEnums.QuestSize;

import java.time.LocalDateTime;

// One quest in the admin's approval queue: everything needed to decide, including the
// poster's real name (only admins see this list; students see aliases).
public record PendingQuestDto(
		Integer id,
		String title,
		String description,
		QuestSize size,
		int reward,
		String location,
		LocalDateTime deadline,
		String categoryName,
		Integer posterId,
		String posterName,
		QuestStatus status,
		Integer repostedFromId, // null unless it's a repost
		LocalDateTime createdAt
) {

	// Call inside a transaction: poster, category and repostedFrom are loaded from the quest.
	public static PendingQuestDto from(Quest quest) {
		return new PendingQuestDto(
				quest.getId(),
				quest.getTitle(),
				quest.getDescription(),
				quest.getSize(),
				quest.getReward(),
				quest.getLocation(),
				quest.getDeadline(),
				quest.getCategory().getName(),
				quest.getPoster().getId(),
				quest.getPoster().getFullName(),
				quest.getStatus(),
				quest.getRepostedFrom() == null ? null : quest.getRepostedFrom().getId(),
				quest.getCreatedAt());
	}
}
