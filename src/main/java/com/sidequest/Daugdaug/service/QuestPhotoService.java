package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestPhotos;
import com.sidequest.Daugdaug.repository.QuestPhotosRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class QuestPhotoService {
    private static final int MAX_PHOTOS_PER_QUEST = 5;

    private final QuestRepository questRepository;
    private final QuestPhotosRepository photosRepository;

    @Transactional
    public List<QuestPhotos> addPhotos(int questId, int userId, List<String> urls) {
        Quest quest = questRepository.findById(questId)
                .orElseThrow(() -> new NotFoundException("Quest " + questId + " not found"));
        if (quest.getPoster().getId() != userId) {
            throw new BadRequestException("Only the quest poster can add photos");
        }
        if (urls == null || urls.isEmpty()) {
            throw new BadRequestException("At least one photo URL is required");
        }

        int existingCount = photosRepository.findByQuestId(questId).size();
        checkPhotoLimit(existingCount, urls.size());
        for (String url : urls) {
            if (url == null || url.isBlank()) {
                throw new BadRequestException("Photo URL cannot be blank");
            }
            if (!isImage(url)) {
                throw new BadRequestException("Only .jpg, .png, and .webp images are allowed");
            }
        }

        return urls.stream().map(url -> {
            QuestPhotos photo = new QuestPhotos();
            photo.setQuest(quest);
            photo.setImageURL(url.trim());
            return photosRepository.save(photo);
        }).toList();
    }

    public boolean isImage(String fileName) {
        if (fileName == null || fileName.isBlank()) return false;
        String path = fileName.trim().split("[?#]", 2)[0].toLowerCase(Locale.ROOT);
        return path.endsWith(".jpg") || path.endsWith(".png") || path.endsWith(".webp");
    }

    public boolean checkPhotoLimit(int existingCount, int photosToAdd) {
        if (existingCount < 0 || photosToAdd < 0 || existingCount + photosToAdd > MAX_PHOTOS_PER_QUEST) {
            throw new BadRequestException("A quest can have at most 5 photos");
        }
        return true;
    }
}
