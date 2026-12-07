package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.SavedQuests;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedQuestRepository extends JpaRepository<SavedQuests, Integer> {

    List<SavedQuests> findByUserIdOrderBySavedAtDesc(Integer userId);

    boolean existsByUserIdAndQuestId(Integer userId, Integer questId);
}
