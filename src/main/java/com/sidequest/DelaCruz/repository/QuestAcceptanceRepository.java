package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.QuestAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestAcceptanceRepository extends JpaRepository<QuestAcceptance, Integer> {

    List<QuestAcceptance> findByAdventurerId(Integer adventurerId);

    List<QuestAcceptance> findByAdventurerIdAndStatus(Integer adventurerId, String status);

    List<QuestAcceptance> findByQuestId(Integer questId);

    boolean existsByQuestIdAndAdventurerId(Integer questId, Integer adventurerId);

    // Used by ProfileService (Objective 1).
    List<QuestAcceptance> findAllByAdventurerId(int adventurerId);
}
