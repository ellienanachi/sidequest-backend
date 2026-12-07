package com.sidequest.Sanchez.community.dto;

import jakarta.validation.constraints.NotNull;

// userId = the person opening the chat (stand-in until login exists).
public record MarkReadRequest(
		@NotNull Integer questId,
		@NotNull Integer userId
) {
}
