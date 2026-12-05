package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.service.ProfileService;
import com.sidequest.common.web.BadRequestException;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.sidequest.Daugdaug.controller.ApiDtos.ProfileResponse;
import com.sidequest.Daugdaug.controller.ApiDtos.QuestResponse;

@RestController
@RequestMapping("/api/profiles")
@AllArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    public record UpdateRequest(int yearLevel, String program) { }
    public record QuestHistoryResponse(List<QuestResponse> posted, List<QuestResponse> accepted) { }

    @GetMapping("/{userId}")
    public ProfileResponse get(@PathVariable int userId, HttpSession session) {
        requireOwner(userId, session);
        return ProfileResponse.from(profileService.getProfile(userId));
    }

    @PutMapping("/{userId}")
    public ProfileResponse update(@PathVariable int userId, @RequestBody UpdateRequest request, HttpSession session) {
        int requesterId = requireOwner(userId, session);
        ProfileService.ProfileUpdateRequest serviceRequest = new ProfileService.ProfileUpdateRequest(
                requesterId, request.yearLevel(), request.program());
        return ProfileResponse.from(profileService.updateProfile(userId, serviceRequest));
    }

    @GetMapping("/{userId}/quest-history")
    public QuestHistoryResponse questHistory(@PathVariable int userId, HttpSession session) {
        requireOwner(userId, session);
        ProfileService.QuestHistory history = profileService.getQuestHistory(userId);
        return new QuestHistoryResponse(history.posted().stream().map(QuestResponse::from).toList(),
                history.accepted().stream().map(QuestResponse::from).toList());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int userId, HttpSession session) {
        profileService.deleteProfile(userId, requireOwner(userId, session));
    }

    private int requireOwner(int userId, HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            throw new BadRequestException("Login is required");
        }
        int requesterId = (Integer) session.getAttribute("userId");
        if (requesterId != userId) throw new BadRequestException("Only the profile owner can access it");
        return requesterId;
    }
}
