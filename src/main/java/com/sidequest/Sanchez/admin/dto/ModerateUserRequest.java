package com.sidequest.Sanchez.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON body of POST /api/admin/users/{id}/suspend and /ban, e.g.
// {"adminId": 7, "reason": "Kept asking adventurers to do graded work after a warning"}
// An admin always says why. The ERD has no column for it, so for now it's in the response and the server log.
public record ModerateUserRequest(
		// Stand-in until login exists: then it comes from the logged-in admin instead of the body.
		@NotNull Integer adminId,
		@NotBlank @Size(max = 250) String reason
) {
}
