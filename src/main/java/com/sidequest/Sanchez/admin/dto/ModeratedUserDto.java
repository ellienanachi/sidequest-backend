package com.sidequest.Sanchez.admin.dto;

import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;

// One row on the admin's Users page, and the result of suspend / ban / reinstate.
// The admin sees the email so they know exactly who it is. No password hash.
public record ModeratedUserDto(
		Integer id,
		String email,
		String fullName,
		Role role,
		Status status,
		Status previousStatus, // what it was before this action; null when just listing
		String reason          // the admin's reason for this action; null when just listing
) {

	public static ModeratedUserDto from(Users user) {
		return from(user, null, null);
	}

	public static ModeratedUserDto from(Users user, Status previousStatus, String reason) {
		return new ModeratedUserDto(
				user.getId(),
				user.getEmail(),
				user.getFullName(),
				user.getRole(),
				user.getStatus(),
				previousStatus,
				reason);
	}
}
