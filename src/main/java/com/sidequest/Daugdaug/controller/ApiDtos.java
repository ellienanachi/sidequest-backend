package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.entity.Category;
import com.sidequest.Daugdaug.entity.Profile;
import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestPhotos;
import com.sidequest.Daugdaug.entity.Users;

import java.time.LocalDateTime;

public final class ApiDtos {
    private ApiDtos() { }

    public record UserResponse(int id, String email, String fullName, String role, String status,
                               String tier, int energy, String preferredLocation) {
        public static UserResponse from(Users user) {
            return new UserResponse(user.getId(), user.getEmail(), user.getFullName(),
                    user.getRole().name(), user.getStatus().name(), user.getTier().name(),
                    user.getEnergy(), user.getPreferredLocation());
        }
    }

    public record QuestResponse(int id, int posterId, int categoryId, String title, String description,
                                String size, int reward, String location, String status,
                                LocalDateTime deadline, LocalDateTime createdAt, Integer repostedFromId) {
        public static QuestResponse from(Quest quest) {
            Integer repostedFromId = quest.getRepostedFrom() == null ? null : quest.getRepostedFrom().getId();
            return new QuestResponse(quest.getId(), quest.getPoster().getId(), quest.getCategory().getId(),
                    quest.getTitle(), quest.getDescription(), quest.getSize().name(), quest.getReward(),
                    quest.getLocation(), quest.getStatus().name(), quest.getDeadline(), quest.getCreatedAt(),
                    repostedFromId);
        }
    }

    public record ProfileResponse(int id, int userId, int yearLevel, String program) {
        public static ProfileResponse from(Profile profile) {
            return new ProfileResponse(profile.getId(), profile.getUsers().getId(),
                    profile.getYearLevel(), profile.getProgram());
        }
    }

    public record CategoryResponse(int id, String name, long openQuestCount) {
        public static CategoryResponse from(Category category, long openQuestCount) {
            return new CategoryResponse(category.getId(), category.getName(), openQuestCount);
        }
    }

    public record PhotoResponse(int id, int questId, String imageUrl) {
        public static PhotoResponse from(QuestPhotos photo) {
            return new PhotoResponse(photo.getId(), photo.getQuest().getId(), photo.getImageURL());
        }
    }
}
