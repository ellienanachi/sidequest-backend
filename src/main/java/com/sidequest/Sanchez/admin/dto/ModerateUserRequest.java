package com.sidequest.Sanchez.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The JSON body of POST /api/admin/users/{id}/suspend and /ban, e.g.
// {"reason": "Kept asking adventurers to do graded work after a warning"}
// An admin always says why. The ERD has no column for it, so for now it's in the response and the server log.
public record ModerateUserRequest(
		@NotBlank @Size(max = 250) String reason
) {
}
