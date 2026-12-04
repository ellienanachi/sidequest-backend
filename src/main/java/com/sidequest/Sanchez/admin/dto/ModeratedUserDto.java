package com.sidequest.Sanchez.admin.dto;

import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;

// One row on the admin's Users page, and the result of suspend / ban / reinstate.
// The admin sees the student ID and email so they know exactly who it is. No password hash.
public record ModeratedUserDto(
		Long id,
		String studentId,
		String email,
		String fullName,
		Role role,
		UserStatus status,
		UserStatus previousStatus, // what it was before this action; null when just listing
		String reason              // the admin's reason for this action; null when just listing
) {
	public static ModeratedUserDto from(User user) {
		return from(user, null, null);
	}

	public static ModeratedUserDto from(User user, UserStatus previousStatus, String reason) {
		return new ModeratedUserDto(
				user.getId(),
				user.getStudentId(),
				user.getEmail(),
				user.getFullName(),
				user.getRole(),
				user.getStatus(),
				previousStatus,
				reason);
	}
}
