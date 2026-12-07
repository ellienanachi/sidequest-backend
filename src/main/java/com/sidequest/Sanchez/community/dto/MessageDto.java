package com.sidequest.Sanchez.community.dto;

import com.sidequest.Sanchez.community.entity.Message;

import java.time.LocalDateTime;

// One chat bubble. The page compares senderId with the logged-in user to put it left or right.
public record MessageDto(
		Long id,
		Integer questId,
		Integer senderId,
		String senderName,
		String body,
		LocalDateTime sentAt,
		LocalDateTime readAt // null = the other person hasn't opened it yet
) {
	// Call inside a transaction: sender and quest are lazy.
	public static MessageDto from(Message message) {
		return new MessageDto(
				message.getId(),
				message.getQuest().getId(),
				message.getSender().getId(),
				message.getSender().getFullName(),
				message.getBody(),
				message.getSentAt(),
				message.getReadAt());
	}
}
