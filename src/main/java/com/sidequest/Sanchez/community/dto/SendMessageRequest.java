package com.sidequest.Sanchez.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// senderId is a stand-in until login (Spring Security) exists; then it comes from the session.
public record SendMessageRequest(
		@NotNull Long questId,
		@NotNull Long senderId,
		@NotBlank @Size(max = 2000) String body
) {
}
