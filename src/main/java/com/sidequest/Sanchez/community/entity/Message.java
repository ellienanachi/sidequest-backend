package com.sidequest.Sanchez.community.entity;

import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.quest.entity.Quest;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// Chat message between a quest giver and an adventurer about a quest (Objective 5, Messages page).
// There's no receiver column: the quest already says who the two people are
// (the quest giver and the adventurer who accepted it).
@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "quest_id", nullable = false)
	private Quest quest;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sender_id", nullable = false)
	private User sender;

	@Column(nullable = false, length = 2000)
	private String body;

	@CreationTimestamp
	@Column(name = "sent_at", nullable = false, updatable = false)
	private LocalDateTime sentAt;

	// When the other person opened the chat. Null means unread, which drives the unread badge.
	@Column(name = "read_at")
	private LocalDateTime readAt;
}
