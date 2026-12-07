package com.sidequest.Sanchez.admin.dto;

import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON body of POST /api/reports, e.g.
// {"reporterId": 4, "targetType": "QUEST", "targetId": 4, "reason": "The reward is lower than what was agreed"}
// targetType: QUEST (a post), USER (a person) or ACCEPTANCE (a dispute about a quest in progress).
public record CreateReportRequest(
		// Stand-in until login exists: then it comes from the logged-in user instead of the body.
		@NotNull Integer reporterId,
		@NotNull ReportTargetType targetType,
		@NotNull Integer targetId,
		@NotBlank @Size(max = 1000) String reason
) {
}
