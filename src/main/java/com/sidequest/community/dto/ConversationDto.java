package com.sidequest.community.dto;

import com.sidequest.quest.entity.QuestStatus;
import com.sidequest.transaction.entity.AcceptanceStatus;

import java.time.LocalDateTime;

// One row in the Messages page's conversation list: one quest, the other person, the last message.
public record ConversationDto(
		Long questId,
		String questTitle,
		QuestStatus questStatus,
		AcceptanceStatus acceptanceStatus,
		boolean closed,            // true when the acceptance was cancelled or refunded: read-only
		Long otherUserId,
		String otherUserName,
		String lastMessage,        // null when nobody has written yet
		Long lastSenderId,
		LocalDateTime lastSentAt,
		long unreadCount           // messages from the other person you haven't opened
) {
}
