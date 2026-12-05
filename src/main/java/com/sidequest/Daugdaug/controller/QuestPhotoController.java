package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.service.QuestPhotoService;
import com.sidequest.common.web.BadRequestException;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.sidequest.Daugdaug.controller.ApiDtos.PhotoResponse;

@RestController
@RequestMapping("/api/quests/{questId}/photos")
@AllArgsConstructor
public class QuestPhotoController {
    private final QuestPhotoService photoService;

    public record AddPhotosRequest(List<String> urls) { }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<PhotoResponse> add(@PathVariable int questId, @RequestBody AddPhotosRequest request,
                                  HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            throw new BadRequestException("Login is required");
        }
        int userId = (Integer) session.getAttribute("userId");
        return photoService.addPhotos(questId, userId, request.urls()).stream().map(PhotoResponse::from).toList();
    }
}
