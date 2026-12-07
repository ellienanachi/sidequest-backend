package com.sidequest.Sanchez.admin.dto;

import jakarta.validation.constraints.NotNull;

// The JSON body of POST /api/admin/users/{id}/reinstate, e.g. {"adminId": 7}
public record ReinstateUserRequest(
		// Stand-in until login exists: then it comes from the logged-in admin instead of the body.
		@NotNull Integer adminId
) {
}
