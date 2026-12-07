package com.sidequest.Sanchez.community.dto;

import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;

import java.time.LocalDateTime;

// One row in the Messages page's conversation list: one quest, the other person, the last message.
// The quest's location, deadline and reward are included so the chat's quest strip needs no second call.
public record ConversationDto(
		Integer questId,
		String questTitle,
		String questLocation,
		LocalDateTime questDeadline,
		int questReward,
		QuestStatus questStatus,
		Integer acceptanceId,      // the acceptance this chat belongs to (for reviews, disputes, reports)
		String acceptanceStatus,   // Riley's status text: requested, accepted, in_progress, completed...
		boolean closed,            // true when the acceptance was cancelled or rejected: read-only
		Integer otherUserId,
		String otherUserName,
		String lastMessage,        // null when nobody has written yet
		Integer lastSenderId,
		LocalDateTime lastSentAt,
		long unreadCount           // messages from the other person you haven't opened
) {
}
