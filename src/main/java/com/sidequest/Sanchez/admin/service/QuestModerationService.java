package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.Sanchez.admin.dto.PendingQuestDto;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import com.sidequest.DelaCruz.discovery.entity.Notification;
import com.sidequest.DelaCruz.discovery.entity.NotificationType;
import com.sidequest.DelaCruz.discovery.repository.NotificationRepository;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.Daugdaug.quest.entity.QuestStatus;
import com.sidequest.Daugdaug.quest.repository.QuestRepository;
import com.sidequest.DelaCruz.transaction.entity.EnergyReason;
import com.sidequest.DelaCruz.transaction.entity.EnergyTransaction;
import com.sidequest.DelaCruz.transaction.repository.EnergyTransactionRepository;
import com.sidequest.DelaCruz.transaction.service.EnergyRules;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// Approve or reject quests (Objective 5, Admin Moderation).
// A new quest is PENDING and stays off the Quest Board until an admin approves it.
// Rejecting it gives the quest giver back the energy they spent posting it (the workbook's refund).
@Service
@RequiredArgsConstructor
public class QuestModerationService {

	private final QuestRepository questRepository;
	private final UserRepository userRepository;
	private final NotificationRepository notificationRepository;
	private final EnergyTransactionRepository energyTransactionRepository;

	// The approval queue (PENDING by default), oldest first, so nobody waits too long.
	@Transactional(readOnly = true)
	public List<PendingQuestDto> getByStatus(QuestStatus status) {
		Specification<Quest> hasStatus = (root, query, cb) -> cb.equal(root.get("status"), status);
		return questRepository.findAll(hasStatus, Sort.by("createdAt"))
				.stream()
				.map(PendingQuestDto::from)
				.toList();
	}

	// PENDING -> OPEN: the quest appears on the Quest Board.
	@Transactional
	public PendingQuestDto approve(Long questId, Long adminId) {
		User admin = findAdmin(adminId);
		Quest quest = findPending(questId);
		LocalDateTime now = LocalDateTime.now();

		// Rule 5: a suspended or banned student's quest stays off the board. Rejecting it is still allowed.
		if (quest.getPoster().getStatus() != UserStatus.ACTIVE) {
			throw new BadRequestException("The quest giver's account is "
					+ quest.getPoster().getStatus().name().toLowerCase() + ", so this quest can't be approved");
		}

		// Rule 3: a quest whose deadline already passed can't go on the board.
		if (quest.getDeadline() != null && !quest.getDeadline().isAfter(now)) {
			throw new BadRequestException("The deadline has already passed, so this quest can't be approved");
		}

		quest.setStatus(QuestStatus.OPEN);
		notify(quest, NotificationType.QUEST_APPROVED,
				"Your quest \"" + quest.getTitle() + "\" was approved and is now on the Quest Board.");
		return PendingQuestDto.from(quest); // saved automatically when the transaction ends
	}

	// PENDING -> REJECTED, refund the posting energy, and tell the quest giver why.
	@Transactional
	public PendingQuestDto reject(Long questId, Long adminId, String reason) {
		findAdmin(adminId);
		Quest quest = findPending(questId);
		LocalDateTime now = LocalDateTime.now();

		quest.setStatus(QuestStatus.REJECTED);

		// The workbook's refund: the energy spent posting (1, 2 or 3 by size) comes back.
		User poster = quest.getPoster();
		int refunded = refundEnergy(poster, quest.getSize().getEnergyToPost(), now);
		if (refunded > 0) {
			EnergyTransaction history = new EnergyTransaction();
			history.setUser(poster);
			history.setChange(refunded);
			history.setReason(EnergyReason.QUEST_REJECTED);
			energyTransactionRepository.save(history);
		}

		String refundLine = refunded > 0
				? " Your " + refunded + " energy was refunded."
				: " Your energy was already full, so there was nothing to refund.";
		notify(quest, NotificationType.QUEST_REJECTED,
				"Your quest \"" + quest.getTitle() + "\" was rejected: " + reason.trim() + refundLine);
		return PendingQuestDto.from(quest);
	}

	// Adds the refund to the user's live energy (recovery included), up to their cap.
	// Keeps the minutes already counted toward the next +1, so the refund doesn't reset the timer.
	// Returns how much was actually added (less than the cost if the meter was nearly full).
	static int refundEnergy(User user, int cost, LocalDateTime now) {
		int max = EnergyRules.maxEnergy(user, now);
		int current = EnergyRules.currentEnergy(user, now);
		int after = Math.min(max, current + cost);
		long minutesTowardNext = current >= max ? 0
				: Duration.between(user.getEnergyUpdatedAt(), now).toMinutes() % EnergyRules.RECOVERY_MINUTES;
		user.setEnergy(after);
		user.setEnergyUpdatedAt(now.minusMinutes(minutesTowardNext));
		return after - current;
	}

	private void notify(Quest quest, NotificationType type, String message) {
		Notification notification = new Notification();
		notification.setUser(quest.getPoster());
		notification.setQuest(quest);
		notification.setType(type);
		notification.setMessage(message);
		notificationRepository.save(notification);
	}

	// Rules 1 and 2: the quest exists and is still waiting. Approving or rejecting it twice is a conflict.
	private Quest findPending(Long questId) {
		Quest quest = questRepository.findById(questId)
				.orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
		if (quest.getStatus() != QuestStatus.PENDING) {
			throw new ConflictException("This quest isn't waiting for approval (it's "
					+ quest.getStatus().name().toLowerCase().replace('_', ' ') + ")");
		}
		return quest;
	}

	// Rule 4: only admins approve or reject. Spring Security will enforce this later.
	private User findAdmin(Long adminId) {
		User admin = userRepository.findById(adminId)
				.orElseThrow(() -> new NotFoundException("User " + adminId + " not found"));
		if (admin.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only an admin can approve or reject a quest");
		}
		return admin;
	}
}
