package com.sidequest.Daugdaug.repository;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface QuestRepository extends JpaRepository<Quest, Integer> {
    List<Quest> findByPosterId(int posterId);
    List<Quest> findByCategoryId(int categoryId);
    List<Quest> findByTitleContainingIgnoreCase(String title);
    List<Quest> findByStatusAndDeadlineBefore(QuestStatus status, LocalDateTime deadline);
}
