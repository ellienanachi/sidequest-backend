package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.Profile;
import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.repository.ProfileRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final UsersRepository usersRepository;
    private final QuestRepository questRepository;
    private final QuestAcceptanceRepository acceptanceRepository;

    public record QuestHistory(List<Quest> posted, List<Quest> accepted) { }

    public record ProfileUpdateRequest(int requesterId, int yearLevel, String program) { }

    public Profile getProfile(int userId) {
        return findProfile(userId);
    }

    public QuestHistory getQuestHistory(int userId) {
        requireUser(userId);
        List<Quest> posted = questRepository.findByPosterId(userId);
        List<Integer> acceptedQuestIds = acceptanceRepository.findAllByAdventurerId(userId).stream()
                .map(QuestAcceptance::getQuest_id)
                .distinct()
                .toList();
        List<Quest> accepted = questRepository.findAllById(acceptedQuestIds);
        return new QuestHistory(posted, accepted);
    }

    @Transactional
    public Profile updateProfile(int userId, ProfileUpdateRequest request) {
        if (request == null) throw new BadRequestException("Profile update is required");
        if (request.requesterId() != userId) {
            throw new BadRequestException("Only the profile owner can edit it");
        }
        if (request.yearLevel() < 1 || request.yearLevel() > 5) {
            throw new BadRequestException("Year level must be between 1 and 5");
        }
        if (request.program() == null || request.program().isBlank()) {
            throw new BadRequestException("Program is required");
        }

        Profile profile = profileRepository.findByUsersId(userId).orElseGet(() -> {
            Profile newProfile = new Profile();
            newProfile.setUsers(requireUser(userId));
            return newProfile;
        });
        profile.setYearLevel(request.yearLevel());
        profile.setProgram(request.program().trim());
        return profileRepository.save(profile);
    }

    @Transactional
    public void deleteProfile(int userId, int requesterId) {
        if (requesterId != userId) throw new BadRequestException("Only the profile owner can delete it");
        profileRepository.delete(findProfile(userId));
    }

    private Profile findProfile(int userId) {
        return profileRepository.findByUsersId(userId)
                .orElseThrow(() -> new NotFoundException("Profile for user " + userId + " not found"));
    }

    private Users requireUser(int userId) {
        return usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }
}
