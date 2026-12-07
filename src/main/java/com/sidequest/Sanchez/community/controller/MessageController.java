package com.sidequest.Sanchez.community.controller;

import com.sidequest.Sanchez.community.dto.ConversationDto;
import com.sidequest.Sanchez.community.dto.MarkReadDto;
import com.sidequest.Sanchez.community.dto.MarkReadRequest;
import com.sidequest.Sanchez.community.dto.MessageDto;
import com.sidequest.Sanchez.community.dto.SendMessageRequest;
import com.sidequest.Sanchez.community.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Messages page (Objective 5). userId / senderId are stand-ins until login exists.
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

	private final MessageService messageService;

	// GET /api/messages/conversations?userId=1 -> Juan's chats, newest first, with unread counts.
	@GetMapping("/conversations")
	public List<ConversationDto> getConversations(@RequestParam Integer userId) {
		return messageService.getConversations(userId);
	}

	// GET /api/messages?questId=9&userId=1 -> the chat about quest 9, oldest first.
	@GetMapping
	public List<MessageDto> getThread(@RequestParam Integer questId, @RequestParam Integer userId) {
		return messageService.getThread(questId, userId);
	}

	// POST /api/messages -> 201 and the new message.
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MessageDto send(@Valid @RequestBody SendMessageRequest request) {
		return messageService.send(request);
	}

	// POST /api/messages/read -> marks the other person's messages in that chat as read.
	@PostMapping("/read")
	public MarkReadDto markRead(@Valid @RequestBody MarkReadRequest request) {
		return messageService.markRead(request);
	}
}
