package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.QuestAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestAcceptanceRepository extends JpaRepository<QuestAcceptance, Integer> {
    @Query("select acceptance from QuestAcceptance acceptance where acceptance.adventurer_id = :adventurerId")
    List<QuestAcceptance> findAllByAdventurerId(@Param("adventurerId") int adventurerId);
}
