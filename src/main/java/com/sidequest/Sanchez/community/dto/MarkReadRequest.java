package com.sidequest.Sanchez.community.dto;

import jakarta.validation.constraints.NotNull;

// userId = the person opening the chat (stand-in until login exists).
public record MarkReadRequest(
		@NotNull Long questId,
		@NotNull Long userId
) {
}
