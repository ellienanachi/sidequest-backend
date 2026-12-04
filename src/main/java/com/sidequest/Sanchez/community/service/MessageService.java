package com.sidequest.Sanchez.community.service;

import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.Sanchez.community.dto.ConversationDto;
import com.sidequest.Sanchez.community.dto.MarkReadDto;
import com.sidequest.Sanchez.community.dto.MarkReadRequest;
import com.sidequest.Sanchez.community.dto.MessageDto;
import com.sidequest.Sanchez.community.dto.SendMessageRequest;
import com.sidequest.Sanchez.community.entity.Message;
import com.sidequest.Sanchez.community.repository.MessageRepository;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.Daugdaug.quest.repository.QuestRepository;
import com.sidequest.DelaCruz.transaction.entity.AcceptanceStatus;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import com.sidequest.DelaCruz.transaction.repository.QuestAcceptanceRepository;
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
// and the adventurer who accepted it. Nobody else can join; an admin can read it for a dispute.
@Service
@RequiredArgsConstructor
public class MessageService {

	// Newest conversation first; chats where nobody has written yet go last.
	private static final Comparator<ConversationDto> NEWEST_FIRST =
			Comparator.comparing(ConversationDto::lastSentAt, Comparator.nullsLast(Comparator.reverseOrder()));

	private final MessageRepository messageRepository;
	private final UserRepository userRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;

	// The conversation list: one row per quest the student is in, as giver or adventurer.
	@Transactional(readOnly = true)
	public List<ConversationDto> getConversations(Long userId) {
		findUser(userId);

		// The same quest can appear twice (e.g. an earlier acceptance that was cancelled), so collect quest ids first.
		Set<Long> questIds = new LinkedHashSet<>();
		messageRepository.findAcceptancesInvolving(userId).forEach(a -> questIds.add(a.getQuest().getId()));

		List<ConversationDto> conversations = new ArrayList<>();
		for (Long questId : questIds) {
			QuestAcceptance chat = currentAcceptance(acceptanceRepository.findByQuestId(questId)).orElseThrow();
			// An adventurer who cancelled and was replaced no longer has this chat.
			if (!isInChat(chat, userId)) {
				continue;
			}
			User other = otherPerson(chat, userId);
			Message last = messageRepository
					.findFirstByQuestIdAndSenderIdInOrderBySentAtDescIdDesc(questId, people(chat))
					.orElse(null);
			long unread = messageRepository.countByQuestIdAndSenderIdAndReadAtIsNull(questId, other.getId());

			conversations.add(new ConversationDto(
					questId,
					chat.getQuest().getTitle(),
					chat.getQuest().getLocation(),
					chat.getQuest().getDeadline(),
					chat.getQuest().getReward(),
					chat.getQuest().getStatus(),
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
	public List<MessageDto> getThread(Long questId, Long userId) {
		User user = findUser(userId);
		QuestAcceptance chat = findChat(questId);
		if (!isInChat(chat, userId) && user.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only the quest giver and the adventurer can see this chat");
		}
		return messageRepository.findByQuestIdAndSenderIdInOrderBySentAtAscIdAsc(questId, people(chat)).stream()
				.map(MessageDto::from)
				.toList();
	}

	@Transactional
	public MessageDto send(SendMessageRequest request) {
		User sender = findUser(request.senderId());

		// Rule 1: suspended, banned or unverified accounts can't send messages.
		if (sender.getStatus() != UserStatus.ACTIVE) {
			throw new BadRequestException("Only active accounts can send messages");
		}

		// Rule 2: someone must have accepted the quest, and only those two people can write.
		QuestAcceptance chat = findChat(request.questId());
		if (!isInChat(chat, sender.getId())) {
			throw new BadRequestException("Only the quest giver and the adventurer can send messages here");
		}

		// Rule 3: once the acceptance is cancelled or refunded, the chat is read-only.
		if (isClosed(chat.getStatus())) {
			throw new ConflictException("This chat is closed because the quest was "
					+ chat.getStatus().name().toLowerCase());
		}

		Message message = new Message();
		message.setQuest(chat.getQuest());
		message.setSender(sender);
		message.setBody(request.body().trim());
		return MessageDto.from(messageRepository.save(message));
	}

	// Called when a student opens a chat: the other person's messages become read (clears the badge).
	@Transactional
	public MarkReadDto markRead(MarkReadRequest request) {
		findUser(request.userId());
		QuestAcceptance chat = findChat(request.questId());
		if (!isInChat(chat, request.userId())) {
			throw new BadRequestException("Only the quest giver and the adventurer can see this chat");
		}
		User other = otherPerson(chat, request.userId());
		int marked = messageRepository.markRead(request.questId(), other.getId(), LocalDateTime.now());
		return new MarkReadDto(request.questId(), marked);
	}

	// A quest's chat follows its newest acceptance: if an adventurer cancels and someone else
	// accepts, the new adventurer takes over the chat. Ids only go up, so the highest id is the newest.
	static Optional<QuestAcceptance> currentAcceptance(List<QuestAcceptance> acceptances) {
		return acceptances.stream().max(Comparator.comparing(QuestAcceptance::getId));
	}

	static boolean isInChat(QuestAcceptance chat, Long userId) {
		return chat.getQuest().getPoster().getId().equals(userId)
				|| chat.getAdventurer().getId().equals(userId);
	}

	static boolean isClosed(AcceptanceStatus status) {
		return status == AcceptanceStatus.CANCELLED || status == AcceptanceStatus.REFUNDED;
	}

	private static User otherPerson(QuestAcceptance chat, Long userId) {
		User giver = chat.getQuest().getPoster();
		return giver.getId().equals(userId) ? chat.getAdventurer() : giver;
	}

	// The two people whose messages belong in this chat.
	private static List<Long> people(QuestAcceptance chat) {
		return List.of(chat.getQuest().getPoster().getId(), chat.getAdventurer().getId());
	}

	private QuestAcceptance findChat(Long questId) {
		Quest quest = questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
		return currentAcceptance(acceptanceRepository.findByQuestId(quest.getId()))
				.orElseThrow(() -> new BadRequestException("No one has accepted this quest yet, so there's no chat"));
	}

	private User findUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}
}
