package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.Sanchez.community.dto.ConversationDto;
import com.sidequest.Sanchez.community.dto.MarkReadDto;
import com.sidequest.Sanchez.community.dto.MarkReadRequest;
import com.sidequest.Sanchez.community.dto.MessageDto;
import com.sidequest.Sanchez.community.dto.SendMessageRequest;
import com.sidequest.Sanchez.community.entity.Message;
import com.sidequest.Sanchez.community.repository.MessageRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// Messages page (Objective 5): a private one-to-one chat per quest, between the quest giver
// and the adventurer whose request they accepted. Nobody else can join; an admin can read it for a dispute.
@Service
@RequiredArgsConstructor
public class MessageService {

	// Riley's acceptance statuses that have a chat. "requested" (not accepted yet) and "rejected" don't.
	private static final Set<String> CHAT_STATUSES = Set.of("accepted", "in_progress", "completed", "cancelled");

	// Newest conversation first; chats where nobody has written yet go last.
	private static final Comparator<ConversationDto> NEWEST_FIRST =
			Comparator.comparing(ConversationDto::lastSentAt, Comparator.nullsLast(Comparator.reverseOrder()));

	private final MessageRepository messageRepository;
	private final UsersRepository userRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;

	// The conversation list: one row per quest the student is in, as giver or adventurer.
	@Transactional(readOnly = true)
	public List<ConversationDto> getConversations(Integer userId) {
		findUser(userId);

		// The same quest can appear more than once (several requests, or a cancelled one), so collect quest ids first.
		Set<Integer> questIds = new LinkedHashSet<>();
		messageRepository.findAcceptancesInvolving(userId).forEach(a -> questIds.add(a.getQuestId()));

		List<ConversationDto> conversations = new ArrayList<>();
		for (Integer questId : questIds) {
			Optional<QuestAcceptance> current = currentAcceptance(acceptanceRepository.findByQuestId(questId));
			if (current.isEmpty()) {
				continue; // only requests so far: no chat until the quest giver accepts one
			}
			QuestAcceptance chat = current.get();
			Quest quest = findQuest(questId);
			// An adventurer who cancelled and was replaced no longer has this chat.
			if (!isInChat(chat, quest, userId)) {
				continue;
			}
			Users other = findUser(otherPersonId(chat, quest, userId));
			Message last = messageRepository
					.findFirstByQuestIdAndSenderIdInOrderBySentAtDescIdDesc(questId, people(chat, quest))
					.orElse(null);
			long unread = messageRepository.countByQuestIdAndSenderIdAndReadAtIsNull(questId, other.getId());

			conversations.add(new ConversationDto(
					questId,
					quest.getTitle(),
					quest.getLocation(),
					quest.getDeadline(),
					quest.getReward(),
					quest.getStatus(),
					chat.getId(),
					chat.getStatus(),
					isClosed(chat.getStatus()),
					other.getId(),
					other.getFullName(),
					last == null ? null : last.getBody(),
					last == null ? null : last.getSender().getId(),
					last == null ? null : last.getSentAt(),
					unread));
		}
		conversations.sort(NEWEST_FIRST);
		return conversations;
	}

	// One chat, oldest message first. Only the two people in it, or an admin checking a dispute.
	@Transactional(readOnly = true)
	public List<MessageDto> getThread(Integer questId, Integer userId) {
		Users user = findUser(userId);
		Quest quest = findQuest(questId);
		QuestAcceptance chat = findChat(quest);
		if (!isInChat(chat, quest, userId) && user.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only the quest giver and the adventurer can see this chat");
		}
		return messageRepository.findByQuestIdAndSenderIdInOrderBySentAtAscIdAsc(questId, people(chat, quest)).stream()
				.map(MessageDto::from)
				.toList();
	}

	@Transactional
	public MessageDto send(SendMessageRequest request) {
		Users sender = findUser(request.senderId());

		// Rule 1: suspended, banned or unverified accounts can't send messages.
		if (sender.getStatus() != Status.ACTIVE) {
			throw new BadRequestException("Only active accounts can send messages");
		}
		// Rule 2: the quest giver must have accepted someone, and only those two people can write.
		Quest quest = findQuest(request.questId());
		QuestAcceptance chat = findChat(quest);
		if (!isInChat(chat, quest, sender.getId())) {
			throw new BadRequestException("Only the quest giver and the adventurer can send messages here");
		}
		// Rule 3: once the acceptance is cancelled, the chat is read-only.
		if (isClosed(chat.getStatus())) {
			throw new ConflictException("This chat is closed because the quest was " + chat.getStatus());
		}

		Message message = new Message();
		message.setQuest(quest);
		message.setSender(sender);
		message.setBody(request.body().trim());
		return MessageDto.from(messageRepository.save(message));
	}

	// Called when a student opens a chat: the other person's messages become read (clears the badge).
	@Transactional
	public MarkReadDto markRead(MarkReadRequest request) {
		findUser(request.userId());
		Quest quest = findQuest(request.questId());
		QuestAcceptance chat = findChat(quest);
		if (!isInChat(chat, quest, request.userId())) {
			throw new BadRequestException("Only the quest giver and the adventurer can see this chat");
		}
		int otherId = otherPersonId(chat, quest, request.userId());
		int marked = messageRepository.markRead(request.questId(), otherId, LocalDateTime.now());
		return new MarkReadDto(request.questId(), marked);
	}

	// A quest's chat follows its newest acceptance that the quest giver accepted: if an adventurer
	// cancels and someone else is accepted, the new adventurer takes over the chat.
	// Ids only go up, so the highest id is the newest.
	static Optional<QuestAcceptance> currentAcceptance(List<QuestAcceptance> acceptances) {
		return acceptances.stream()
				.filter(a -> CHAT_STATUSES.contains(a.getStatus()))
				.max(Comparator.comparing(QuestAcceptance::getId));
	}

	static boolean isInChat(QuestAcceptance chat, Quest quest, int userId) {
		return quest.getPoster().getId() == userId
				|| chat.getAdventurerId() == userId;
	}

	static boolean isClosed(String status) {
		return "cancelled".equals(status);
	}

	private static int otherPersonId(QuestAcceptance chat, Quest quest, int userId) {
		int giverId = quest.getPoster().getId();
		return giverId == userId ? chat.getAdventurerId() : giverId;
	}

	// The two people whose messages belong in this chat.
	private static List<Integer> people(QuestAcceptance chat, Quest quest) {
		return List.of(quest.getPoster().getId(), chat.getAdventurerId());
	}

	private QuestAcceptance findChat(Quest quest) {
		return currentAcceptance(acceptanceRepository.findByQuestId(quest.getId()))
				.orElseThrow(() -> new BadRequestException("No one has been accepted for this quest yet, so there's no chat"));
	}

	private Quest findQuest(Integer questId) {
		return questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
	}

	private Users findUser(Integer userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}
}
