package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.service.QuestService;
import com.sidequest.common.web.BadRequestException;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import com.sidequest.Daugdaug.controller.ApiDtos.QuestResponse;

@RestController
@RequestMapping("/api/quests")
@AllArgsConstructor
public class QuestController {
    private final QuestService questService;

    public record QuestRequest(int categoryId, String title, String description,
                               int reward, String location, LocalDateTime deadline) { }
    public record EditQuestRequest(int categoryId, String title, String description,
                                   int reward, String location, LocalDateTime deadline,
                                   List<String> imageUrls) { }

    @GetMapping
    public List<QuestResponse> list(@RequestParam(required = false) Integer posterId,
                                    @RequestParam(required = false) Integer categoryId,
                                    @RequestParam(required = false) String search) {
        List<Quest> quests;
        if (posterId != null) quests = questService.getQuestsByPoster(posterId);
        else if (categoryId != null) quests = questService.getQuestsByCategory(categoryId);
        else if (search != null) quests = questService.search(search);
        else quests = questService.listQuests();
        return quests.stream().map(QuestResponse::from).toList();
    }

    @GetMapping("/{questId}")
    public QuestResponse get(@PathVariable int questId) {
        return QuestResponse.from(questService.getQuest(questId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestResponse post(@RequestBody QuestRequest request, HttpSession session) {
        return QuestResponse.from(questService.postQuest(requireLogin(session), request.categoryId(),
                request.title(), request.description(), request.reward(), request.location(),
                request.deadline(), List.of()));
    }

    @PutMapping("/{questId}")
    public QuestResponse edit(@PathVariable int questId, @RequestBody EditQuestRequest request, HttpSession session) {
        return QuestResponse.from(questService.editQuest(questId, requireLogin(session), request.categoryId(),
                request.title(), request.description(), request.reward(), request.location(),
                request.deadline(), request.imageUrls()));
    }

    @PostMapping("/{questId}/cancel")
    public QuestResponse cancel(@PathVariable int questId, HttpSession session) {
        return QuestResponse.from(questService.cancelQuest(questId, requireLogin(session)));
    }

    @DeleteMapping("/{questId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int questId, HttpSession session) {
        questService.deleteQuest(questId, requireLogin(session));
    }

    @PostMapping("/{questId}/repost")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestResponse repost(@PathVariable int questId, HttpSession session) {
        return QuestResponse.from(questService.repostQuest(questId, requireLogin(session)));
    }

    private int requireLogin(HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            throw new BadRequestException("Login is required");
        }
        return (Integer) session.getAttribute("userId");
    }
}
