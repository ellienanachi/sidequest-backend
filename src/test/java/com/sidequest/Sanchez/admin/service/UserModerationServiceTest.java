package com.sidequest.Sanchez.admin.service;

import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Sanchez.admin.service.UserModerationService.Action;
import com.sidequest.common.web.ConflictException;
import org.junit.jupiter.api.Test;

import static com.sidequest.Sanchez.admin.service.UserModerationService.statusAfter;
import static org.junit.jupiter.api.Assertions.*;

// Which account status changes an admin can make.
class UserModerationServiceTest {

	@Test
	void suspendOnlyAnActiveAccount() {
		assertEquals(Status.SUSPENDED, statusAfter(Action.SUSPEND, Status.ACTIVE));
		assertThrows(ConflictException.class, () -> statusAfter(Action.SUSPEND, Status.SUSPENDED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.SUSPEND, Status.BANNED));
	}

	@Test
	void banAnActiveOrSuspendedAccount() {
		assertEquals(Status.BANNED, statusAfter(Action.BAN, Status.ACTIVE));
		assertEquals(Status.BANNED, statusAfter(Action.BAN, Status.SUSPENDED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.BAN, Status.BANNED));
	}

	@Test
	void reinstateASuspendedOrBannedAccount() {
		assertEquals(Status.ACTIVE, statusAfter(Action.REINSTATE, Status.SUSPENDED));
		assertEquals(Status.ACTIVE, statusAfter(Action.REINSTATE, Status.BANNED));
		assertThrows(ConflictException.class, () -> statusAfter(Action.REINSTATE, Status.ACTIVE));
	}

	@Test
	void unverifiedAccountsAreLeftToTheStudentIdCheck() {
		for (Action action : Action.values()) {
			assertThrows(ConflictException.class, () -> statusAfter(action, Status.PENDING));
		}
	}
}
