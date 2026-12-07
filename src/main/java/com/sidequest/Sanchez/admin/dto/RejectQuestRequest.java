package com.sidequest.Sanchez.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON body of POST /api/admin/quests/{id}/reject, e.g.
// {"adminId": 7, "reason": "Asking for answers to a graded exam isn't allowed"}
// The reason is sent to the quest giver in their notification (Riley's notifications keep 255
// characters, so a very long title + reason is shortened with "...").
public record RejectQuestRequest(
		@NotNull Integer adminId,
		@NotBlank @Size(max = 250) String reason
) {
}
