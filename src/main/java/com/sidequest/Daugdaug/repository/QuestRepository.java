package com.sidequest.Daugdaug.repository;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface QuestRepository extends JpaRepository<Quest, Integer> {
    List<Quest> findByPosterId(int posterId);
    List<Quest> findByCategoryId(int categoryId);
    List<Quest> findByTitleContainingIgnoreCase(String title);
    List<Quest> findByStatusAndDeadlineBefore(QuestStatus status, LocalDateTime deadline);

    @Query("select count(q) from Quest q where q.category.id = :categoryId and q.status = :status")
    long countByCategoryIdAndStatus(@Param("categoryId") int categoryId,
                                    @Param("status") QuestStatus status);
}
