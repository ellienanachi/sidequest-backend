package com.sidequest.chad.admin.service;

import com.sidequest.hynes.account.entity.UserStatus;
import com.sidequest.chad.admin.service.UserModerationService.Action;
import com.sidequest.common.web.ConflictException;
import org.junit.jupiter.api.Test;

import static com.sidequest.chad.admin.service.UserModerationService.statusAfter;
import static org.junit.jupiter.api.Assertions.*;

// Which account status changes an admin can make.
class UserModerationServiceTest {

	@Test
	void suspendOnlyAnActiveAccount() {
		assertEquals(UserStatus.SUSPENDED, statusAfter(Action.SUSPEND, UserStatus.ACTIVE));
		assertThrows(ConflictException.class, () -> statusAfter(Action.SUSPEND, UserStatus.SUSPENDED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.SUSPEND, UserStatus.BANNED));
	}

	@Test
	void banAnActiveOrSuspendedAccount() {
		assertEquals(UserStatus.BANNED, statusAfter(Action.BAN, UserStatus.ACTIVE));
		assertEquals(UserStatus.BANNED, statusAfter(Action.BAN, UserStatus.SUSPENDED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.BAN, UserStatus.BANNED));
	}

	@Test
	void reinstateASuspendedOrBannedAccount() {
		assertEquals(UserStatus.ACTIVE, statusAfter(Action.REINSTATE, UserStatus.SUSPENDED));
		assertEquals(UserStatus.ACTIVE, statusAfter(Action.REINSTATE, UserStatus.BANNED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.REINSTATE, UserStatus.ACTIVE));
	}

	@Test
	void unverifiedAccountsAreLeftToTheStudentIdCheck() {
		for (Action action : Action.values()) {
			assertThrows(ConflictException.class, () -> statusAfter(action, UserStatus.PENDING));
		}
	}
}
