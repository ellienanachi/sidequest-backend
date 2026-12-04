package com.sidequest.Sanchez.community.repository;

import com.sidequest.Sanchez.community.entity.Message;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

	// One chat, oldest first. senderIds = the quest giver and the current adventurer, so messages
	// from an earlier adventurer who cancelled don't show up in the new adventurer's chat.
	List<Message> findByQuestIdAndSenderIdInOrderBySentAtAscIdAsc(Long questId, Collection<Long> senderIds);

	// The newest message, for the conversation list preview.
	Optional<Message> findFirstByQuestIdAndSenderIdInOrderBySentAtDescIdDesc(Long questId, Collection<Long> senderIds);

	// Unread = sent by the other person and not opened yet.
	long countByQuestIdAndSenderIdAndReadAtIsNull(Long questId, Long senderId);

	// Marks the other person's messages as read when you open the chat. Returns how many changed.
	@Modifying
	@Query("update Message m set m.readAt = :now "
			+ "where m.quest.id = :questId and m.sender.id = :otherUserId and m.readAt is null")
	int markRead(@Param("questId") Long questId, @Param("otherUserId") Long otherUserId,
			@Param("now") LocalDateTime now);

	// Every acceptance a student is part of, as the quest giver or as the adventurer: their chats.
	// Kept here so the Objective 3-4 repository (QuestAcceptanceRepository) stays untouched.
	@Query("select a from QuestAcceptance a join fetch a.quest q join fetch q.poster join fetch a.adventurer "
			+ "where q.poster.id = :userId or a.adventurer.id = :userId")
	List<QuestAcceptance> findAcceptancesInvolving(@Param("userId") Long userId);
}
