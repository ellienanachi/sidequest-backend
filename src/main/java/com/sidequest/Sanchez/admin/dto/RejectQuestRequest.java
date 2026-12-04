package com.sidequest.Sanchez.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON body of POST /api/admin/quests/{id}/reject, e.g.
// {"adminId": 7, "reason": "Asking for answers to a graded exam isn't allowed"}
// The reason is sent to the quest giver in their notification. 250 max so the whole message
// (title up to 150 + reason + the refund line) fits the notification's 500 characters.
public record RejectQuestRequest(
		@NotNull Long adminId,
		@NotBlank @Size(max = 250) String reason
) {
}
