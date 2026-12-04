package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.Sanchez.admin.dto.ModeratedUserDto;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Suspend or ban a student who breaks the community guidelines (Objective 5, Admin Moderation,
// Transaction 2), and reinstate them later. It only changes users.status; the other services
// check that status:
//   - send messages, file reports, write reviews (Objective 5): ACTIVE only
//   - an admin can't approve a pending quest from someone who isn't ACTIVE
//   - posting and accepting quests (Objectives 2 to 4) should check it too once they exist
@Slf4j
@Service
@RequiredArgsConstructor
public class UserModerationService {

	public enum Action { SUSPEND, BAN, REINSTATE }

	private final UserRepository userRepository;

	// The admin's Users page, A to Z. ?status=SUSPENDED shows only suspended accounts.
	@Transactional(readOnly = true)
	public List<ModeratedUserDto> getUsers(UserStatus status) {
		return userRepository.findAll(Sort.by("fullName")).stream()
				.filter(user -> status == null || user.getStatus() == status)
				.map(ModeratedUserDto::from)
				.toList();
	}

	@Transactional
	public ModeratedUserDto suspend(Long userId, Long adminId, String reason) {
		return apply(Action.SUSPEND, userId, adminId, reason.trim());
	}

	@Transactional
	public ModeratedUserDto ban(Long userId, Long adminId, String reason) {
		return apply(Action.BAN, userId, adminId, reason.trim());
	}

	@Transactional
	public ModeratedUserDto reinstate(Long userId, Long adminId) {
		return apply(Action.REINSTATE, userId, adminId, null);
	}

	private ModeratedUserDto apply(Action action, Long userId, Long adminId, String reason) {
		User admin = findAdmin(adminId);
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

		// Rule 2: admins can't be suspended or banned (this also stops an admin locking themselves out).
		if (user.getRole() == Role.ADMIN) {
			throw new BadRequestException("Admins can't be suspended, banned or reinstated");
		}

		UserStatus before = user.getStatus();
		user.setStatus(statusAfter(action, before)); // saved automatically when the transaction ends

		// No ERD column for the reason yet, so the log is the record of who did what and why.
		log.info("Admin {} {} user {} ({} -> {}){}", admin.getId(), action.name().toLowerCase(), user.getId(),
				before, user.getStatus(), reason == null ? "" : ": " + reason);
		return ModeratedUserDto.from(user, before, reason);
	}

	// Rule 3, which status changes are allowed:
	//   suspend:   ACTIVE -> SUSPENDED (temporary, until an admin reinstates them)
	//   ban:       ACTIVE or SUSPENDED -> BANNED
	//   reinstate: SUSPENDED or BANNED -> ACTIVE
	// A PENDING account was never verified, so the admin rejects its student ID instead.
	static UserStatus statusAfter(Action action, UserStatus current) {
		if (current == UserStatus.PENDING) {
			throw new ConflictException("This account isn't verified yet. Check its student ID instead");
		}
		return switch (action) {
			case SUSPEND -> {
				if (current != UserStatus.ACTIVE) {
					throw new ConflictException("This account is already " + label(current));
				}
				yield UserStatus.SUSPENDED;
			}
			case BAN -> {
				if (current == UserStatus.BANNED) {
					throw new ConflictException("This account is already banned");
				}
				yield UserStatus.BANNED;
			}
			case REINSTATE -> {
				if (current == UserStatus.ACTIVE) {
					throw new ConflictException("This account is already active");
				}
				yield UserStatus.ACTIVE;
			}
		};
	}

	// Rule 1: only admins. Spring Security will enforce this later.
	private User findAdmin(Long adminId) {
		User admin = userRepository.findById(adminId)
				.orElseThrow(() -> new NotFoundException("User " + adminId + " not found"));
		if (admin.getRole() != Role.ADMIN) {
			throw new BadRequestException("Only an admin can suspend, ban or reinstate a user");
		}
		return admin;
	}

	private static String label(UserStatus status) {
		return status.name().toLowerCase();
	}
}
