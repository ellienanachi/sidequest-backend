package com.sidequest.Sanchez.community.dto;

// How many of the other person's messages were just marked as read (0 if there were none).
public record MarkReadDto(Integer questId, int markedRead) {
}
