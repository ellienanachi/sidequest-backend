package com.sidequest.Sanchez.community.dto;

import com.sidequest.Daugdaug.quest.entity.QuestStatus;
import com.sidequest.DelaCruz.transaction.entity.AcceptanceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// One row in the Messages page's conversation list: one quest, the other person, the last message.
// The quest's location, deadline and reward are included so the chat's quest strip needs no second call.
public record ConversationDto(
		Long questId,
		String questTitle,
		String questLocation,
		LocalDateTime questDeadline,
		BigDecimal questReward,
		QuestStatus questStatus,
		Long acceptanceId,         // the acceptance this chat belongs to (for reviews, disputes, reports)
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
