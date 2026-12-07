package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.Category;
import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.entity.QuestPhotos;
import com.sidequest.Daugdaug.entity.UserEnums.QuestSize;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.CategoryRepository;
import com.sidequest.Daugdaug.repository.QuestPhotosRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class QuestService {
    private final QuestRepository questRepository;
    private final UsersRepository usersRepository;
    private final CategoryRepository categoryRepository;
    private final QuestPhotosRepository photosRepository;
    private final QuestAcceptanceRepository acceptanceRepository;

    public Quest getQuest(int questId) {
        return findQuest(questId);
    }

    public List<Quest> listQuests() {
        return questRepository.findAll();
    }

    public List<Quest> getQuestsByPoster(int posterId) {
        requireUser(posterId);
        return questRepository.findByPosterId(posterId);
    }

    public List<Quest> getQuestsByCategory(int categoryId) {
        requireCategory(categoryId);
        return questRepository.findByCategoryId(categoryId);
    }

    public List<Quest> search(String title) {
        if (title == null || title.isBlank()) throw new BadRequestException("Search title is required");
        return questRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    @Transactional
    public Quest createQuest(int posterId, int categoryId, String title, String description,
                                int reward, String location, LocalDateTime deadline, List<String> imageUrls) {
        return postQuest(posterId, categoryId, title, description, reward, location, deadline, imageUrls);
    }

    @Transactional
    public Quest postQuest(int posterId, int categoryId, String title, String description,
                           int reward, String location, LocalDateTime deadline, List<String> imageUrls) {
        validate(title, deadline);
        Users poster = requireUser(posterId);
        if (poster.getStatus() != Status.ACTIVE) {
            throw new BadRequestException("Only active users can post quests");
        }
        QuestSize questSize = sizeForReward(reward);
        int energyCost = energyCost(questSize);
        if (poster.getEnergy() < energyCost) {
            throw new BadRequestException("Not enough energy to post this quest");
        }

        Category category = requireCategory(categoryId);
        poster.setEnergy(poster.getEnergy() - energyCost);
        usersRepository.save(poster);

        Quest quest = new Quest();
        quest.setPoster(poster);
        quest.setCategory(category);
        quest.setTitle(title.trim());
        quest.setDescription(description);
        quest.setSize(questSize);
        quest.setReward(reward);
        quest.setLocation(normalizeLocation(location));
        quest.setStatus(QuestStatus.PENDING);
        quest.setDeadline(deadline);
        quest.setCreatedAt(LocalDateTime.now());
        Quest saved = questRepository.save(quest);
        if (imageUrls != null) {
            for (String imageUrl : imageUrls) {
                if (imageUrl != null && !imageUrl.isBlank()) {
                    QuestPhotos photo = new QuestPhotos();
                    photo.setQuest(saved);
                    photo.setImageURL(imageUrl.trim());
                    photosRepository.save(photo);
                }
            }
        }
        return findQuest(saved.getId());
    }

    @Transactional
    public Quest cancelQuest(int questId, int requesterId) {
        Quest quest = findQuest(questId);
        requireEditableByPoster(quest, requesterId);
        quest.setStatus(QuestStatus.CANCELLED);
        return questRepository.save(quest);
    }

    @Transactional
    public void deleteQuest(int questId, int requesterId) {
        Quest quest = findQuest(questId);
        requireEditableByPoster(quest, requesterId);
        // Once someone has requested it, the quest has acceptances (and maybe a chat) pointing at it,
        // so deleting it would break them. Cancel it instead.
        if (!acceptanceRepository.findByQuestId(questId).isEmpty()) {
            throw new ConflictException("Someone already requested this quest, so it can't be deleted. Cancel it instead");
        }
        photosRepository.deleteAll(photosRepository.findByQuestId(questId));
        questRepository.delete(quest);
    }

    @Transactional
    public Quest editQuest(int questId, int requesterId, int categoryId, String title, String description,
                           int reward, String location, LocalDateTime deadline,
                           List<String> imageUrls) {
        Quest quest = findQuest(questId);
        requireEditableByPoster(quest, requesterId);
        validate(title, deadline);
        QuestSize questSize = sizeForReward(reward);
        quest.setCategory(requireCategory(categoryId));
        quest.setTitle(title.trim());
        quest.setDescription(description);
        quest.setSize(questSize);
        quest.setReward(reward);
        quest.setLocation(normalizeLocation(location));
        quest.setDeadline(deadline);
        Quest saved = questRepository.save(quest);

        if (imageUrls != null) {
            photosRepository.deleteAll(photosRepository.findByQuestId(questId));
            for (String imageUrl : imageUrls) {
                if (imageUrl != null && !imageUrl.isBlank()) {
                    QuestPhotos photo = new QuestPhotos();
                    photo.setQuest(saved);
                    photo.setImageURL(imageUrl.trim());
                    photosRepository.save(photo);
                }
            }
        }
        return findQuest(saved.getId());
    }

    @Transactional
    public Quest repostQuest(int questId, int userId) {
        Quest original = findQuest(questId);
        if (original.getPoster().getId() != userId) {
            throw new BadRequestException("Only the quest poster can repost it");
        }
        if (original.getStatus() != QuestStatus.COMPLETED && original.getStatus() != QuestStatus.EXPIRED) {
            throw new BadRequestException("Only completed or expired quests can be reposted");
        }
        Users poster = original.getPoster();
        if (poster.getStatus() != Status.ACTIVE) {
            throw new BadRequestException("Only active users can repost quests");
        }
        int repostEnergyCost = energyCost(original.getSize());
        if (poster.getEnergy() < repostEnergyCost) {
            throw new BadRequestException("Not enough energy to repost this quest");
        }

        Quest repost = new Quest();
        repost.setPoster(original.getPoster());
        repost.setCategory(original.getCategory());
        repost.setTitle(original.getTitle());
        repost.setDescription(original.getDescription());
        repost.setSize(original.getSize());
        repost.setReward(original.getReward());
        repost.setLocation(original.getLocation());
        repost.setDeadline(LocalDateTime.now().plusDays(7));
        repost.setCreatedAt(LocalDateTime.now());
        repost.setStatus(QuestStatus.PENDING);
        repost.setRepostedFrom(original);
        poster.setEnergy(poster.getEnergy() - repostEnergyCost);
        usersRepository.save(poster);
        Quest saved = questRepository.save(repost);

        for (QuestPhotos originalPhoto : photosRepository.findByQuestId(original.getId())) {
            QuestPhotos photo = new QuestPhotos();
            photo.setQuest(saved);
            photo.setImageURL(originalPhoto.getImageURL());
            photosRepository.save(photo);
        }
        return findQuest(saved.getId());
    }

    @Scheduled(fixedDelayString = "${sidequest.quests.expiry-check-delay-ms:60000}")
    @Transactional
    public void expireOverdueQuests() {
        LocalDateTime now = LocalDateTime.now();
        List<Quest> overdue = questRepository.findByStatusAndDeadlineBefore(QuestStatus.OPEN, now);
        for (Quest quest : overdue) {
            quest.setStatus(QuestStatus.EXPIRED);
        }
        questRepository.saveAll(overdue);
    }

    public QuestSize sizeForReward(int reward) {
        if (reward < 30) throw new BadRequestException("Reward must be at least P30");
        if (reward <= 100) return QuestSize.SMALL;
        if (reward <= 350) return QuestSize.MEDIUM;
        return QuestSize.LARGE;
    }

    private void requireEditableByPoster(Quest quest, int requesterId) {
        if (quest.getPoster().getId() != requesterId) {
            throw new BadRequestException("Only the quest poster can edit or cancel it");
        }
        if (quest.getStatus() != QuestStatus.PENDING && quest.getStatus() != QuestStatus.OPEN) {
            throw new BadRequestException("Only pending or open quests can be edited or cancelled");
        }
    }

    private int energyCost(QuestSize size) {
        return switch (size) {
            case SMALL -> 1;
            case MEDIUM -> 2;
            case LARGE -> 3;
        };
    }

    private String normalizeLocation(String location) {
        return location == null || location.isBlank() ? "Anywhere" : location.trim();
    }

    private void validate(String title, LocalDateTime deadline) {
        if (title == null || title.isBlank()) throw new BadRequestException("Title is required");
        if (deadline != null && deadline.isBefore(LocalDateTime.now())) throw new BadRequestException("Deadline must be in the future");
    }

    private Users requireUser(int id) {
        return usersRepository.findById(id).orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    private Category requireCategory(int id) {
        return categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private Quest findQuest(int id) {
        return questRepository.findById(id).orElseThrow(() -> new NotFoundException("Quest " + id + " not found"));
    }

}
