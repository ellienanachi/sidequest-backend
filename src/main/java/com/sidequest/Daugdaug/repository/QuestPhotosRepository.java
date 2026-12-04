package com.sidequest.Daugdaug.repository;

import com.sidequest.Daugdaug.entity.QuestPhotos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestPhotosRepository extends JpaRepository<QuestPhotos, Integer> {
    List<QuestPhotos> findByQuestId(int questId);
}