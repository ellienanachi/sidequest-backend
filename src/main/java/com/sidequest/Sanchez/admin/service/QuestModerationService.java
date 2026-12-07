package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.entity.UserEnums.QuestSize;
import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.service.NotificationService;
import com.sidequest.Sanchez.admin.dto.PendingQuestDto;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Approve or reject quests (Objective 5, Admin Moderation).
// A new quest is PENDING and stays off the Quest Board until an admin approves it.
// Rejecting it gives the quest giver back the energy they spent posting it (the workbook's refund).
@Service
@RequiredArgsConstructor
public class QuestModerationService {

	// Riley's notifications table keeps up to 255 characters per message.
	private static final int MAX_NOTIFICATION_LENGTH = 255;

	private final QuestRepository questRepository;
	private final UsersRepository userRepository;
	private final NotificationService notificationService;

	// The approval queue (PENDING by default), oldest first, so nobody waits too long.
	@Transactional(readOnly = true)
	public List<PendingQuestDto> getByStatus(QuestStatus status) {
		return questRepository.findAll(Sort.by("createdAt")).stream()
				.filter(quest -> quest.getStatus() == status)
				.map(PendingQuestDto::from)
				.toList();
	}

	// PENDING -> OPEN: the quest appears on the Quest Board.
	@Transactional
	public PendingQuestDto approve(Integer questId, Integer adminId) {
		findAdmin(adminId);
		Quest quest = findPending(questId);
		LocalDateTime now = LocalDateTime.now();

		// Rule 5: a suspended or banned student's quest stays off the board. Rejecting it is still allowed.
		if (quest.getPoster().getStatus() != Status.ACTIVE) {
			throw new BadRequestException("The quest giver's account is "
					+ quest.getPoster().getStatus().name().toLowerCase() + ", so this quest can't be approved");
		}
		// Rule 3: a quest whose deadline already passed can't go on the board.
		if (quest.getDeadline() != null && !quest.getDeadline().isAfter(now)) {
			throw new BadRequestException("The deadline has already passed, so this quest can't be approved");
		}

		quest.setStatus(QuestStatus.OPEN);
		notify(quest, "quest_approved",
				"Your quest \"" + quest.getTitle() + "\" was approved and is now on the Quest Board.");
		return PendingQuestDto.from(quest); // saved automatically when the transaction ends
	}

	// PENDING -> REJECTED, refund the posting energy, and tell the quest giver why.
	@Transactional
	public PendingQuestDto reject(Integer questId, Integer adminId, String reason) {
		findAdmin(adminId);
		Quest quest = findPending(questId);

		quest.setStatus(QuestStatus.REJECTED);

		// The workbook's refund: Hynes's postQuest took 1, 2 or 3 energy by size, so give it back.
		Users poster = quest.getPoster();
		int refunded = postingCost(quest.getSize());
		poster.setEnergy(poster.getEnergy() + refunded);

		notify(quest, "quest_rejected", "Your quest \"" + quest.getTitle() + "\" was rejected and your "
				+ refunded + " energy was refunded. Reason: " + reason.trim());
		return PendingQuestDto.from(quest);
	}

	// The same costs as Hynes's QuestService uses when a quest is posted.
	static int postingCost(QuestSize size) {
		return switch (size) {
			case SMALL -> 1;
			case MEDIUM -> 2;
			case LARGE -> 3;
		};
	}

	// Uses Riley's NotificationService, so it shows up on the quest giver's notifications page.
	private void notify(Quest quest, String type, String message) {
		String text = message.length() > MAX_NOTIFICATION_LENGTH
				? message.substring(0, MAX_NOTIFICATION_LENGTH - 3) + "..."
				: message;
		notificationService.notifyUser(quest.getPoster().getId(), quest.getId(), type, text);
	}

	// Rules 1 and 2: the quest exists and is still waiting. Approving or rejecting it twice is a conflict.
	private Quest findPending(Integer questId) {
		Quest quest = questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
		if (quest.getStatus() != QuestStatus.PENDING) {
			throw new ConflictException("This quest isn't waiting for approval (it's "
					+ quest.getStatus().name().toLowerCase() + ")");
		}
		return quest;
	}

	// Rule 4: only admins approve or reject. Spring Security will enforce this later.
	private Users findAdmin(Integer adminId) {
		Users admin = userRepository.findById(adminId)
				.orElseThrow(() -> new NotFoundException("User " + adminId + " not found"));
		if (admin.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only an admin can approve or reject a quest");
		}
		return admin;
	}
}
